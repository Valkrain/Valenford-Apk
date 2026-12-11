import {
  BiomeId,
  BuildingPortal,
  CreatureDisposition,
  Enemy,
  Landmark,
  NPC,
  TileType,
  WorldMap,
  WorldNode,
  ZoneData,
  ZonePortal,
} from './types';

function seededRand(seed: number) {
  let s = seed % 2147483647;
  if (s <= 0) s += 2147483646;
  return () => {
    s = (s * 16807) % 2147483647;
    return (s - 1) / 2147483646;
  };
}

// Each biome is its own 380 x 380 map (144,400 tiles per biome zone)
export const MAP_SIZE = 380;
export const PLAYER_SPAWN = { x: 190, y: 190 };

export const BIOME_ORDER: BiomeId[] = ['valenford', 'woods', 'ironcrag', 'coast', 'caldera', 'ruins'];

export const BIOME_META: Record<BiomeId, { name: string; shortName: string; danger: string; color: string }> = {
  valenford: { name: 'Town of Valenford', shortName: 'Valenford', danger: 'Sanctuary', color: '#c89b3c' },
  woods: { name: 'Whispering Woods', shortName: 'Woods', danger: 'Tier I', color: '#34d399' },
  ironcrag: { name: 'Ironcrag Foothills', shortName: 'Ironcrag', danger: 'Tier II', color: '#fbbf24' },
  coast: { name: 'Sunlit Coast', shortName: 'Coast', danger: 'Tier I', color: '#38bdf8' },
  caldera: { name: 'Ashen Caldera', shortName: 'Caldera', danger: 'Tier III', color: '#fb923c' },
  ruins: { name: 'Haunted Ruins', shortName: 'Ruins', danger: 'Tier IV', color: '#c084fc' },
};

function createInteriorMap(
  width: number,
  height: number,
  floorTile: TileType,
  runnerTile: TileType | null,
  biome: BiomeId
): WorldMap {
  const tiles: TileType[][] = [];
  const biomes: BiomeId[][] = [];
  const cx = Math.floor(width / 2);
  for (let y = 0; y < height; y++) {
    tiles[y] = [];
    biomes[y] = [];
    for (let x = 0; x < width; x++) {
      biomes[y][x] = biome;
      const isBorder = x === 0 || y === 0 || x === width - 1 || y === height - 1;
      const isExitDoor = y === height - 1 && x === cx;
      if (isBorder && !isExitDoor) {
        tiles[y][x] = 'wall';
      } else if (isExitDoor) {
        tiles[y][x] = 'wood_floor';
      } else if (runnerTile && Math.abs(x - cx) <= 1 && y >= 2 && y <= height - 2) {
        tiles[y][x] = runnerTile;
      } else {
        tiles[y][x] = floorTile;
      }
    }
  }
  return { width, height, tiles, biomes };
}

function createDungeonInteriorMap(
  biome: BiomeId,
  variant: 'watchtower' | 'cavern' | 'crypt' | 'sanctum'
): WorldMap {
  if (variant === 'watchtower' || variant === 'sanctum') {
    const width = 15;
    const height = 15;
    const floorTile: TileType = variant === 'watchtower' ? 'wood_floor' : 'ruins_floor';
    const runnerTile: TileType = variant === 'watchtower' ? 'stone' : 'carpet';
    const map = createInteriorMap(width, height, floorTile, runnerTile, biome);
    const pillars: [number, number][] = [
      [4, 4],
      [10, 4],
      [4, 10],
      [10, 10],
    ];
    for (const [px, py] of pillars) {
      map.tiles[py][px] = 'wall';
    }
    if (variant === 'sanctum') {
      // Twin reflecting rune basins in north corners
      map.tiles[2][2] = 'water';
      map.tiles[2][3] = 'water';
      map.tiles[2][11] = 'water';
      map.tiles[2][12] = 'water';
    }
    return map;
  }

  // Multi-room 21x21 dungeon (West Wing, Central Hall, East Wing, North Boss Sanctum)
  const width = 21;
  const height = 21;
  const floorTile: TileType = variant === 'cavern' ? 'stone' : 'ruins_floor';
  const accentTile: TileType = variant === 'cavern' ? 'dirt' : 'cobble';
  const tiles: TileType[][] = [];
  const biomes: BiomeId[][] = [];
  const cx = Math.floor(width / 2); // 10

  for (let y = 0; y < height; y++) {
    tiles[y] = [];
    biomes[y] = [];
    for (let x = 0; x < width; x++) {
      biomes[y][x] = biome;
      const isBorder = x === 0 || y === 0 || x === width - 1 || y === height - 1;
      const isExitDoor = y === height - 1 && x === cx;
      if (isBorder && !isExitDoor) {
        tiles[y][x] = 'wall';
      } else if (isExitDoor) {
        tiles[y][x] = floorTile;
      } else {
        tiles[y][x] = floorTile;
      }
    }
  }

  // Partition walls dividing South Entry, West/East Wings, and North Boss Sanctum
  for (let x = 1; x < width - 1; x++) {
    // Divider between South Entry Vestibule and Central Hall (doorway x = 9..11)
    if (x < 9 || x > 11) tiles[14][x] = 'wall';
    // Divider between Central Hall / Wings and North Boss Sanctum (doorway x = 9..11)
    if (x < 9 || x > 11) tiles[6][x] = 'wall';
  }
  for (let y = 7; y <= 13; y++) {
    // Side doorways between West Wing / Central Hall / East Wing at y = 9..11
    if (y < 9 || y > 11) {
      tiles[y][6] = 'wall';
      tiles[y][14] = 'wall';
    }
  }
  // Carved accent runner along main north-south spine
  for (let y = 2; y <= height - 2; y++) {
    for (let x = 9; x <= 11; x++) {
      if (tiles[y][x] !== 'wall') tiles[y][x] = accentTile;
    }
  }
  // Side room water pockets for caverns, pillars for crypts
  if (variant === 'cavern') {
    tiles[8][2] = 'water';
    tiles[8][3] = 'water';
    tiles[12][17] = 'water';
    tiles[12][18] = 'water';
  } else {
    tiles[8][8] = 'wall';
    tiles[8][12] = 'wall';
    tiles[12][8] = 'wall';
    tiles[12][12] = 'wall';
  }

  return { width, height, tiles, biomes };
}

function carveSecretEnclosure(
  tiles: TileType[][],
  cx: number,
  cy: number,
  floorTile: TileType,
  openingDir: 'N' | 'S' | 'E' | 'W'
) {
  const r = 7;
  for (let dy = -r; dy <= r; dy++) {
    for (let dx = -r; dx <= r; dx++) {
      const tx = cx + dx;
      const ty = cy + dy;
      if (tx <= 2 || ty <= 2 || tx >= MAP_SIZE - 3 || ty >= MAP_SIZE - 3) continue;
      const onPerimeter = Math.abs(dx) === r || Math.abs(dy) === r;
      if (onPerimeter) {
        const isGap =
          (openingDir === 'N' && dy === -r && Math.abs(dx) <= 1) ||
          (openingDir === 'S' && dy === r && Math.abs(dx) <= 1) ||
          (openingDir === 'W' && dx === -r && Math.abs(dy) <= 1) ||
          (openingDir === 'E' && dx === r && Math.abs(dy) <= 1);
        tiles[ty][tx] = isGap ? floorTile : 'wall';
      } else {
        tiles[ty][tx] = floorTile;
      }
    }
  }
}

function createBlankBiomeGrid(
  biome: BiomeId,
  pickTile: (x: number, y: number, r: number) => TileType,
  rand: () => number
): { tiles: TileType[][]; biomes: BiomeId[][] } {
  const tiles: TileType[][] = [];
  const biomes: BiomeId[][] = [];
  for (let y = 0; y < MAP_SIZE; y++) {
    tiles[y] = [];
    biomes[y] = [];
    for (let x = 0; x < MAP_SIZE; x++) {
      biomes[y][x] = biome;
      tiles[y][x] = pickTile(x, y, rand());
    }
  }
  return { tiles, biomes };
}

function addBorderWalls(tiles: TileType[][]) {
  for (let i = 0; i < MAP_SIZE; i++) {
    tiles[0][i] = 'wall';
    tiles[MAP_SIZE - 1][i] = 'wall';
    tiles[i][0] = 'wall';
    tiles[i][MAP_SIZE - 1] = 'wall';
  }
}

function carveWindingRoad(
  tiles: TileType[][],
  x0: number,
  y0: number,
  x1: number,
  y1: number,
  wobbleSeed: number,
  roadTile: TileType = 'dirt'
) {
  const steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2;
  if (steps <= 0) return;
  const dx = x1 - x0;
  const dy = y1 - y0;
  const len = Math.hypot(dx, dy) || 1;
  const px = -dy / len;
  const py = dx / len;

  for (let i = 0; i <= steps; i++) {
    const t = i / steps;
    const envelope = Math.sin(t * Math.PI);
    const offset = Math.sin(t * Math.PI * 5 + wobbleSeed) * 3.5 * envelope;
    const cx = Math.round(x0 + dx * t + px * offset);
    const cy = Math.round(y0 + dy * t + py * offset);
    for (let oy = -1; oy <= 1; oy++) {
      for (let ox = -1; ox <= 1; ox++) {
        if (Math.abs(ox) + Math.abs(oy) > 1) continue;
        const tx = cx + ox;
        const ty = cy + oy;
        if (tx <= 0 || ty <= 0 || tx >= MAP_SIZE - 1 || ty >= MAP_SIZE - 1) continue;
        tiles[ty][tx] = tiles[ty][tx] === 'water' ? 'bridge' : roadTile;
      }
    }
  }
}

function createZoneBuilder(zoneId: BiomeId, tiles: TileType[][], biomes: BiomeId[][], rand: () => number) {
  const nodes: WorldNode[] = [];
  const npcs: NPC[] = [];
  const enemies: Enemy[] = [];
  const landmarks: Landmark[] = [];
  const buildings: BuildingPortal[] = [];
  const portals: ZonePortal[] = [];
  const occupied = new Set<string>();
  const markOcc = (x: number, y: number) => occupied.add(`${Math.round(x)},${Math.round(y)}`);

  const isClear = (x: number, y: number) => {
    if (x <= 4 || y <= 4 || x >= MAP_SIZE - 5 || y >= MAP_SIZE - 5) return false;
    const t = tiles[y][x];
    if (
      t === 'wall' ||
      t === 'water' ||
      t === 'cobble' ||
      t === 'forge_floor' ||
      t === 'bridge' ||
      t === 'dirt'
    ) {
      return false;
    }
    return !occupied.has(`${x},${y}`);
  };

  const addPortal = (p: ZonePortal) => {
    portals.push(p);
    // Extend the connecting path seamlessly to the map boundary edge
    const edgeStartX = p.direction === 'W' ? 0 : p.direction === 'E' ? p.x : p.x - 1;
    const edgeEndX = p.direction === 'E' ? MAP_SIZE - 1 : p.direction === 'W' ? p.x : p.x + 1;
    const edgeStartY = p.direction === 'N' ? 0 : p.direction === 'S' ? p.y : p.y - 1;
    const edgeEndY = p.direction === 'S' ? MAP_SIZE - 1 : p.direction === 'N' ? p.y : p.y + 1;
    for (let ty = Math.max(0, edgeStartY); ty <= Math.min(MAP_SIZE - 1, edgeEndY); ty++) {
      for (let tx = Math.max(0, edgeStartX); tx <= Math.min(MAP_SIZE - 1, edgeEndX); tx++) {
        tiles[ty][tx] = 'dirt';
        markOcc(tx, ty);
      }
    }
    // Cobble threshold pad + flanking stone braziers
    for (let dy = -2; dy <= 2; dy++) {
      for (let dx = -2; dx <= 2; dx++) {
        const tx = p.x + dx;
        const ty = p.y + dy;
        if (tx > 0 && ty > 0 && tx < MAP_SIZE - 1 && ty < MAP_SIZE - 1) {
          if (Math.abs(dx) <= 1 && Math.abs(dy) <= 1) {
            tiles[ty][tx] = 'cobble';
          } else if (tiles[ty][tx] === 'wall') {
            tiles[ty][tx] = 'dirt';
          }
          markOcc(tx, ty);
        }
      }
    }
    const bxOff = p.direction === 'N' || p.direction === 'S' ? 2 : 0;
    const byOff = p.direction === 'E' || p.direction === 'W' ? 2 : 0;
    const brazierA = { x: p.x - bxOff, y: p.y - byOff };
    const brazierB = { x: p.x + bxOff, y: p.y + byOff };
    [brazierA, brazierB].forEach((spot, idx) => {
      nodes.push({
        id: `lantern_${p.id}_${idx}`,
        kind: 'lantern',
        name: 'Gate Brazier',
        x: spot.x,
        y: spot.y,
        hp: 999,
        maxHp: 999,
        respawnTimer: 0,
        biome: zoneId,
        blocksMovement: true,
      });
      markOcc(spot.x, spot.y);
    });
  };

  const addBuilding = (b: BuildingPortal) => {
    buildings.push(b);
    for (let dy = -1; dy <= 1; dy++) {
      for (let dx = -1; dx <= 1; dx++) {
        const tx = b.overworldX + dx;
        const ty = b.overworldY + dy;
        if (tiles[ty]?.[tx] === 'wall' || tiles[ty]?.[tx] === 'water') {
          tiles[ty][tx] = zoneId === 'coast' ? 'sand' : zoneId === 'caldera' || zoneId === 'ruins' ? 'ruins_floor' : 'dirt';
        }
        markOcc(tx, ty);
      }
    }
    markOcc(b.doorX, b.doorY);
    if (tiles[b.doorY]?.[b.doorX] === 'wall' || tiles[b.doorY]?.[b.doorX] === 'water') {
      tiles[b.doorY][b.doorX] = 'dirt';
    }
    if (tiles[b.doorY + 1]?.[b.doorX] === 'wall' || tiles[b.doorY + 1]?.[b.doorX] === 'water') {
      tiles[b.doorY + 1][b.doorX] = 'dirt';
    }
    markOcc(b.doorX, b.doorY + 1);

    const iw = b.interiorMap.width;
    const ih = b.interiorMap.height;
    const leftBrazier = b.isDungeon
      ? { x: Math.floor(iw / 2) - 2, y: ih - 3 }
      : { x: 2, y: 3 };
    const rightBrazier = b.isDungeon
      ? { x: Math.floor(iw / 2) + 2, y: ih - 3 }
      : { x: iw - 3, y: 3 };

    const leftTile = b.interiorMap.tiles[leftBrazier.y]?.[leftBrazier.x];
    if (leftTile && leftTile !== 'wall' && leftTile !== 'water') {
      nodes.push({
        id: `brazier_${b.interiorId}_l`,
        kind: 'lantern',
        name: b.isDungeon ? 'Dungeon Torch' : 'Iron Brazier',
        x: leftBrazier.x,
        y: leftBrazier.y,
        hp: 999,
        maxHp: 999,
        respawnTimer: 0,
        biome: zoneId,
        blocksMovement: true,
        interiorId: b.interiorId,
      });
    }
    const rightTile = b.interiorMap.tiles[rightBrazier.y]?.[rightBrazier.x];
    if (rightTile && rightTile !== 'wall' && rightTile !== 'water') {
      nodes.push({
        id: `brazier_${b.interiorId}_r`,
        kind: 'lantern',
        name: b.isDungeon ? 'Dungeon Torch' : 'Iron Brazier',
        x: rightBrazier.x,
        y: rightBrazier.y,
        hp: 999,
        maxHp: 999,
        respawnTimer: 0,
        biome: zoneId,
        blocksMovement: true,
        interiorId: b.interiorId,
      });
    }
  };

  const isTileWalkableForSpawn = (sx: number, sy: number, interiorId?: string) => {
    const tx = Math.round(sx);
    const ty = Math.round(sy);
    if (interiorId) {
      const host = buildings.find((b) => b.interiorId === interiorId);
      if (!host) return false;
      if (tx <= 0 || ty <= 0 || tx >= host.interiorMap.width - 1 || ty >= host.interiorMap.height - 1) {
        return false;
      }
      const t = host.interiorMap.tiles[ty]?.[tx];
      if (!t || t === 'wall' || t === 'water') return false;
      if (Math.hypot(sx - host.exitDoorX, sy - host.exitDoorY) <= 3.2) return false;
      return true;
    }
    if (tx <= 3 || ty <= 3 || tx >= MAP_SIZE - 4 || ty >= MAP_SIZE - 4) return false;
    const t = tiles[ty]?.[tx];
    if (!t || t === 'wall' || t === 'water') return false;
    for (const b of buildings) {
      if (Math.abs(sx - b.overworldX) <= 1.8 && Math.abs(sy - b.overworldY) <= 1.8) {
        return false;
      }
    }
    return true;
  };

  const findSafeSpawn = (x: number, y: number, interiorId?: string): [number, number] | null => {
    if (isTileWalkableForSpawn(x, y, interiorId)) return [x, y];
    const maxR = interiorId ? 4 : 6;
    for (let r = 1; r <= maxR; r++) {
      for (let dy = -r; dy <= r; dy++) {
        for (let dx = -r; dx <= r; dx++) {
          if (Math.abs(dx) !== r && Math.abs(dy) !== r) continue;
          if (isTileWalkableForSpawn(x + dx, y + dy, interiorId)) return [x + dx, y + dy];
        }
      }
    }
    return null;
  };

  const rangedKinds = new Set<Enemy['kind']>([
    'bandit_archer',
    'lich_lord',
    'crystal_fox',
    'tide_drake',
    'ember_salamander',
    'ash_wyvern',
  ]);

  const spawnEnemy = (
    kind: Enemy['kind'],
    name: string,
    x: number,
    y: number,
    hp: number,
    damage: number,
    speed: number,
    lootTable: string[],
    goldDrop: [number, number],
    isBoss = false,
    opts?: {
      disposition?: CreatureDisposition;
      aggroRange?: number;
      attackRange?: number;
      wanderRadius?: number;
      interiorId?: string;
      isElite?: boolean;
      eliteId?: string;
      eliteTitle?: string;
    }
  ) => {
    const spot = findSafeSpawn(x, y, opts?.interiorId);
    if (!spot) return;
    const [sx, sy] = spot;
    const disposition = opts?.disposition ?? 'hostile';
    enemies.push({
      id: opts?.eliteId ?? `enemy_${zoneId}_${enemies.length + 1}`,
      kind,
      name,
      disposition,
      provoked: false,
      isElite: opts?.isElite,
      eliteId: opts?.eliteId,
      eliteTitle: opts?.eliteTitle,
      x: sx,
      y: sy,
      homeX: sx,
      homeY: sy,
      facing: rand() < 0.5 ? 'E' : 'W',
      hp,
      maxHp: hp,
      damage,
      speed,
      aggroRange: opts?.aggroRange ?? (isBoss || opts?.isElite ? 9.5 : disposition === 'friendly' ? 0 : 6.5),
      attackRange: opts?.attackRange ?? (rangedKinds.has(kind) ? 5.2 : 1.45),
      attackCooldown: 0,
      attackTimer: 0,
      windupTimer: 0,
      isBoss,
      hitFlash: 0,
      respawnTimer: 0,
      dead: false,
      lootTable,
      goldDrop,
      walkCycle: rand() * Math.PI * 2,
      aiState: 'idle',
      zoneId,
      interiorId: opts?.interiorId,
      wanderRadius: opts?.wanderRadius ?? (disposition === 'friendly' ? 5.5 : disposition === 'neutral' ? 4.8 : 3.2),
      wanderTimer: rand() * 3.0,
    });
  };

  const build = (): ZoneData => ({
    id: zoneId,
    name: BIOME_META[zoneId].name,
    map: { width: MAP_SIZE, height: MAP_SIZE, tiles, biomes },
    nodes,
    npcs,
    enemies,
    landmarks,
    buildings,
    portals,
  });

  return {
    nodes,
    npcs,
    enemies,
    landmarks,
    markOcc,
    isClear,
    addPortal,
    addBuilding,
    spawnEnemy,
    rand,
    build,
  };
}

function generateValenfordZone(rand: () => number): ZoneData {
  const { tiles, biomes } = createBlankBiomeGrid(
    'valenford',
    (x, y, r) => {
      if (x >= 176 && x <= 204 && y >= 176 && y <= 204) {
        if (x >= 178 && x <= 187 && y >= 177 && y <= 187) return 'forge_floor';
        return 'cobble';
      }
      return r < 0.86 ? 'grass' : 'dirt';
    },
    rand
  );

  // Scenic Silverwind Brook winding south-west through outer meadows
  for (let x = 4; x < 162; x++) {
    const ry = Math.round(272 + Math.sin(x * 0.05) * 9);
    for (let dy = -1; dy <= 1; dy++) {
      if (ry + dy > 2 && ry + dy < MAP_SIZE - 3) tiles[ry + dy][x] = 'water';
    }
  }

  // Roads from Capital Plaza (190, 190) out to the 3 biome gates & west farmstead
  carveWindingRoad(tiles, 190, 174, 190, 9, 0.5);
  carveWindingRoad(tiles, 206, 190, 371, 190, 1.3);
  carveWindingRoad(tiles, 190, 206, 190, 371, 2.1);
  carveWindingRoad(tiles, 174, 190, 46, 190, 2.9);

  // Re-stamp Valenford Plaza cobble & forge apron over road interiors
  for (let y = 176; y <= 204; y++) {
    for (let x = 176; x <= 204; x++) {
      tiles[y][x] = x >= 178 && x <= 187 && y >= 177 && y <= 187 ? 'forge_floor' : 'cobble';
    }
  }

  // Capital Walls (174..206 with 5-tile gates)
  for (let x = 174; x <= 206; x++) {
    if (Math.abs(x - 190) > 2) {
      tiles[174][x] = 'wall';
      tiles[206][x] = 'wall';
    }
  }
  for (let y = 174; y <= 206; y++) {
    if (Math.abs(y - 190) > 2) {
      tiles[y][174] = 'wall';
      tiles[y][206] = 'wall';
    }
  }
  addBorderWalls(tiles);

  const z = createZoneBuilder('valenford', tiles, biomes, rand);

  // Cardinal Portals to neighboring biome maps
  z.addPortal({
    id: 'portal_val_woods',
    fromZone: 'valenford',
    toZone: 'woods',
    label: 'Whispering Woods',
    x: 190,
    y: 9,
    targetX: 190,
    targetY: 365,
    direction: 'N',
  });
  z.addPortal({
    id: 'portal_val_ironcrag',
    fromZone: 'valenford',
    toZone: 'ironcrag',
    label: 'Ironcrag Foothills',
    x: 371,
    y: 190,
    targetX: 15,
    targetY: 190,
    direction: 'E',
  });
  z.addPortal({
    id: 'portal_val_coast',
    fromZone: 'valenford',
    toZone: 'coast',
    label: 'Sunlit Coast',
    x: 190,
    y: 371,
    targetX: 190,
    targetY: 15,
    direction: 'S',
  });

  // 4 Capital Instanced Buildings
  z.addBuilding({
    id: 'bldg_smithy',
    name: 'Valenford Guild Smithy',
    kind: 'smithy',
    interiorId: 'interior_smithy',
    zoneId: 'valenford',
    overworldX: 181,
    overworldY: 181,
    doorX: 181,
    doorY: 183,
    interiorMap: createInteriorMap(13, 13, 'forge_floor', 'stone', 'valenford'),
    spawnX: 6,
    spawnY: 10.2,
    exitDoorX: 6,
    exitDoorY: 12,
    ambientRgb: [152, 128, 114],
  });
  z.addBuilding({
    id: 'bldg_townhall',
    name: 'Valenford Town Hall & Armory',
    kind: 'townhall',
    interiorId: 'interior_townhall',
    zoneId: 'valenford',
    overworldX: 199,
    overworldY: 181,
    doorX: 199,
    doorY: 183,
    interiorMap: createInteriorMap(13, 13, 'wood_floor', 'carpet', 'valenford'),
    spawnX: 6,
    spawnY: 10.2,
    exitDoorX: 6,
    exitDoorY: 12,
    ambientRgb: [168, 158, 146],
  });
  z.addBuilding({
    id: 'bldg_sanctuary',
    name: 'Sanctuary of Light',
    kind: 'sanctuary',
    interiorId: 'interior_sanctuary',
    zoneId: 'valenford',
    overworldX: 181,
    overworldY: 198,
    doorX: 181,
    doorY: 200,
    interiorMap: createInteriorMap(13, 13, 'cobble', 'carpet', 'valenford'),
    spawnX: 6,
    spawnY: 10.2,
    exitDoorX: 6,
    exitDoorY: 12,
    ambientRgb: [148, 160, 184],
  });
  z.addBuilding({
    id: 'bldg_apothecary',
    name: "Mira's Apothecary",
    kind: 'apothecary',
    interiorId: 'interior_apothecary',
    zoneId: 'valenford',
    overworldX: 199,
    overworldY: 198,
    doorX: 199,
    doorY: 200,
    interiorMap: createInteriorMap(13, 13, 'wood_floor', 'carpet', 'valenford'),
    spawnX: 6,
    spawnY: 10.2,
    exitDoorX: 6,
    exitDoorY: 12,
    ambientRgb: [146, 152, 174],
  });

  // Indoor & Outdoor Fixed Nodes
  z.nodes.push(
    {
      id: 'node_anvil_main',
      kind: 'anvil_forge',
      name: 'Guild Master Anvil',
      x: 4,
      y: 4,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: true,
      interiorId: 'interior_smithy',
    },
    {
      id: 'node_shrine_sanctuary',
      kind: 'shrine',
      name: 'Sanctuary Font of Light',
      x: 4,
      y: 4,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: true,
      interiorId: 'interior_sanctuary',
    },
    {
      id: 'node_herb_apothecary',
      kind: 'herb_patch',
      name: 'Apothecary Herb Planter',
      x: 9,
      y: 4,
      hp: 15,
      maxHp: 15,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: false,
      interiorId: 'interior_apothecary',
    },
    {
      id: 'node_bank_val',
      kind: 'bank_chest',
      name: 'Guild Vault Strongbox',
      x: 3,
      y: 4,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: true,
      interiorId: 'interior_townhall',
    },
    {
      id: 'node_bounty_board_val',
      kind: 'bounty_board',
      name: 'Valenford Bounty Board',
      x: 187,
      y: 189,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: true,
    },
    {
      id: 'waystone_valenford_west',
      kind: 'waystone',
      name: 'Westfield Crossroads Waystone',
      x: 52,
      y: 186,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: true,
    }
  );
  z.markOcc(187, 189);

  // Town Square & Gate Braziers
  const braziers: [string, number, number][] = [
    ['lantern_sq_nw', 186, 187],
    ['lantern_sq_ne', 194, 187],
    ['lantern_sq_sw', 186, 193],
    ['lantern_sq_se', 194, 193],
    ['lantern_gate_n1', 187, 173],
    ['lantern_gate_n2', 193, 173],
    ['lantern_gate_s1', 187, 207],
    ['lantern_gate_s2', 193, 207],
    ['lantern_gate_w1', 173, 187],
    ['lantern_gate_w2', 173, 193],
    ['lantern_gate_e1', 207, 187],
    ['lantern_gate_e2', 207, 193],
  ];
  for (const [id, x, y] of braziers) {
    z.nodes.push({
      id,
      kind: 'lantern',
      name: 'Iron Brazier',
      x,
      y,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'valenford',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  // NPCs
  z.npcs.push(
    {
      id: 'npc_torin',
      name: 'Master Torin',
      role: 'Blacksmith',
      x: 7,
      y: 4,
      homeX: 7,
      homeY: 4,
      patrolRadius: 1.2,
      facing: 'S',
      shirtColor: '#6b3e26',
      hairColor: '#5c5552',
      skinColor: '#dfb08c',
      questId: 'fractured_anvil',
      opensForge: true,
      opensMarket: 'smith_supply',
      interiorId: 'interior_smithy',
      zoneId: 'valenford',
    },
    {
      id: 'npc_aldric',
      name: 'Mayor Aldric',
      role: 'Mayor',
      x: 5.5,
      y: 3.5,
      homeX: 5.5,
      homeY: 3.5,
      patrolRadius: 1.0,
      facing: 'S',
      shirtColor: '#364d7a',
      hairColor: '#c9cdd4',
      skinColor: '#f2cbb0',
      questId: 'mayors_ledger',
      opensMarket: 'armory',
      interiorId: 'interior_townhall',
      zoneId: 'valenford',
    },
    {
      id: 'npc_orin_archivist',
      name: 'Chronicler Orin',
      role: 'Scholar',
      x: 9,
      y: 5.5,
      homeX: 9,
      homeY: 5.5,
      patrolRadius: 1.1,
      facing: 'SW',
      shirtColor: '#4c3e73',
      hairColor: '#9ca3af',
      skinColor: '#e8bfa0',
      interiorId: 'interior_townhall',
      zoneId: 'valenford',
    },
    {
      id: 'npc_mira',
      name: 'Alchemist Mira',
      role: 'Alchemist',
      x: 6,
      y: 4,
      homeX: 6,
      homeY: 4,
      patrolRadius: 1.1,
      facing: 'S',
      shirtColor: '#5e3b6e',
      hairColor: '#8c2d19',
      skinColor: '#f2cbb0',
      opensMarket: 'alchemist',
      interiorId: 'interior_apothecary',
      zoneId: 'valenford',
    },
    {
      id: 'npc_healer_town',
      name: 'Healer Elara',
      role: 'Healer',
      x: 7.5,
      y: 4.5,
      homeX: 7.5,
      homeY: 4.5,
      patrolRadius: 1.1,
      facing: 'S',
      shirtColor: '#e2e8f0',
      hairColor: '#b8823c',
      skinColor: '#f2cbb0',
      interiorId: 'interior_sanctuary',
      zoneId: 'valenford',
    },
    {
      id: 'npc_lyra',
      name: 'Captain Lyra',
      role: 'Ranger',
      x: 189,
      y: 176,
      homeX: 189,
      homeY: 176,
      patrolRadius: 1.4,
      facing: 'N',
      shirtColor: '#2d5c3b',
      hairColor: '#b8823c',
      skinColor: '#c68c63',
      questId: 'whispering_blight',
      zoneId: 'valenford',
    },
    {
      id: 'npc_healer_val_field',
      name: 'Wandering Healer Talia',
      role: 'Healer',
      x: 102,
      y: 186,
      homeX: 102,
      homeY: 186,
      patrolRadius: 5,
      facing: 'E',
      shirtColor: '#cbd5e1',
      hairColor: '#6b4226',
      skinColor: '#dfb08c',
      zoneId: 'valenford',
    },
    {
      id: 'npc_crier',
      name: 'Herald Rowan',
      role: 'Herald',
      x: 192,
      y: 188,
      homeX: 192,
      homeY: 188,
      patrolRadius: 1.8,
      facing: 'SW',
      shirtColor: '#8f6b24',
      hairColor: '#4a3525',
      skinColor: '#f2cbb0',
      zoneId: 'valenford',
    }
  );
  z.markOcc(189, 176);
  z.markOcc(192, 188);
  z.markOcc(PLAYER_SPAWN.x, PLAYER_SPAWN.y);
  z.markOcc(52, 186);

  // Landmarks
  z.landmarks.push(
    { id: 'lm_valenford', name: 'Valenford Capital Plaza', x: 190, y: 190, radius: 18, biome: 'valenford', discovered: true },
    { id: 'lm_westfield', name: 'Westfield Meadow', x: 52, y: 188, radius: 14, biome: 'valenford', discovered: false }
  );

  // Countryside Oak Trees, Copper Veins & Herbs
  let count = 1;
  for (let i = 0; i < 2400; i++) {
    const x = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    const y = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    if (x >= 170 && x <= 210 && y >= 170 && y <= 210) continue;
    if (!z.isClear(x, y)) continue;
    const r = rand();
    if (r < 0.56) {
      z.nodes.push({
        id: `node_val_${count++}`,
        kind: 'tree_oak',
        name: 'Oak Tree',
        x,
        y,
        hp: 28,
        maxHp: 28,
        respawnTimer: 0,
        biome: 'valenford',
        blocksMovement: true,
      });
    } else if (r < 0.88) {
      z.nodes.push({
        id: `node_val_${count++}`,
        kind: 'ore_copper',
        name: 'Copper Vein',
        x,
        y,
        hp: 30,
        maxHp: 30,
        respawnTimer: 0,
        biome: 'valenford',
        blocksMovement: true,
      });
    } else {
      z.nodes.push({
        id: `node_val_${count++}`,
        kind: 'herb_patch',
        name: 'Moonleaf Patch',
        x,
        y,
        hp: 15,
        maxHp: 15,
        respawnTimer: 0,
        biome: 'valenford',
        blocksMovement: false,
      });
    }
    z.markOcc(x, y);
  }

  // Friendly & Neutral Wildlife across Valenford's outer meadows & Silverwind Brook
  const valFriendlyCoords: [Enemy['kind'], string, number, number, number][] = [
    ['hare', 'Meadow Hare', 152, 184, 2.2],
    ['hare', 'Meadow Hare', 228, 178, 2.2],
    ['hare', 'Meadow Hare', 164, 224, 2.2],
    ['hare', 'Meadow Hare', 218, 232, 2.2],
    ['hare', 'Meadow Hare', 74, 176, 2.2],
    ['hare', 'Meadow Hare', 112, 212, 2.2],
    ['hare', 'Meadow Hare', 298, 152, 2.2],
    ['hare', 'Meadow Hare', 262, 256, 2.2],
    ['fox', 'Red Fox', 138, 148, 2.35],
    ['fox', 'Red Fox', 246, 134, 2.35],
    ['fox', 'Red Fox', 88, 218, 2.35],
    ['fox', 'Red Fox', 310, 218, 2.35],
    ['fox', 'Red Fox', 142, 294, 2.35],
    ['lumimoth', 'Moonlight Flutterwing', 184, 166, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 214, 198, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 124, 174, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 268, 178, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 66, 192, 1.5],
    ['moss_turtle', 'Mossback River Tortoise', 42, 266, 0.85],
    ['moss_turtle', 'Mossback River Tortoise', 84, 264, 0.85],
    ['moss_turtle', 'Mossback River Tortoise', 118, 278, 0.85],
    ['moss_turtle', 'Mossback River Tortoise', 154, 268, 0.85],
    ['star_fawn', 'Starlight Kirin-Fawn', 62, 164, 2.1],
    ['star_fawn', 'Starlight Kirin-Fawn', 276, 114, 2.1],
    ['star_fawn', 'Starlight Kirin-Fawn', 128, 316, 2.1],
  ];
  for (const [kind, name, cx, cy, spd] of valFriendlyCoords) {
    const isSpirit = kind === 'star_fawn' || kind === 'lumimoth';
    const defDmg = kind === 'fox' || kind === 'star_fawn' ? 5 : 0;
    z.spawnEnemy(
      kind,
      name,
      cx,
      cy,
      30,
      defDmg,
      spd,
      isSpirit ? ['arcane_herb', 'mana_potion'] : ['cured_hide', 'wild_berries'],
      [1, 4],
      false,
      {
        disposition: 'friendly',
        wanderRadius: 6,
      }
    );
  }

  // Neutral Crown Stags roaming outer countryside
  const valStags: [number, number][] = [
    [94, 122], [288, 92], [72, 242], [296, 286], [134, 82], [244, 308], [326, 146],
  ];
  for (const [sx, sy] of valStags) {
    z.spawnEnemy('stag', 'Crown Stag', sx, sy, 58, 9, 2.55, ['roasted_venison', 'cured_hide'], [4, 10], false, {
      disposition: 'neutral',
      wanderRadius: 6.5,
    });
  }

  // Named Elite Quarry of Valenford
  z.spawnEnemy(
    'stag',
    'Aurelius the Gilded Monarch',
    78,
    96,
    135,
    14,
    2.65,
    ['valenford_hearth_pie', 'cured_hide', 'fey_dust', 'waystone_charge'],
    [32, 55],
    false,
    {
      disposition: 'neutral',
      wanderRadius: 5.5,
      isElite: true,
      eliteId: 'elite_aurelius_stag',
      eliteTitle: 'Sovereign of the Outer Meadows',
    }
  );

  return z.build();
}

function generateWoodsZone(rand: () => number): ZoneData {
  const { tiles, biomes } = createBlankBiomeGrid(
    'woods',
    (_x, _y, r) => (r < 0.74 ? 'forest_floor' : 'grass'),
    rand
  );

  // Winding Whispering Brook & Upper Mossy Stream
  for (let x = 2; x < MAP_SIZE - 2; x++) {
    const ry = Math.round(166 + Math.sin(x * 0.055) * 9 + Math.cos(x * 0.024) * 5);
    for (let dy = -1; dy <= 1; dy++) tiles[ry + dy][x] = 'water';
    const ry2 = Math.round(78 + Math.sin(x * 0.07) * 6);
    for (let dy = 0; dy <= 1; dy++) tiles[ry2 + dy][x] = 'water';
  }

  // Roads between Valenford South Gate, Ancient Grove Shrine, Ironcrag East Trail, Mossbrook West, & Caldera NE Pass
  carveWindingRoad(tiles, 190, 371, 190, 56, 0.7);
  carveWindingRoad(tiles, 190, 190, 371, 190, 1.4);
  carveWindingRoad(tiles, 190, 190, 48, 190, 2.2);
  carveWindingRoad(tiles, 254, 190, 371, 88, 3.0);
  // Secret Sylvan Starlight Alcove in deep northwest glade
  carveSecretEnclosure(tiles, 62, 46, 'forest_floor', 'S');
  addBorderWalls(tiles);

  const z = createZoneBuilder('woods', tiles, biomes, rand);

  z.addPortal({
    id: 'portal_woods_val',
    fromZone: 'woods',
    toZone: 'valenford',
    label: 'Town of Valenford',
    x: 190,
    y: 371,
    targetX: 190,
    targetY: 15,
    direction: 'S',
  });
  z.addPortal({
    id: 'portal_woods_ironcrag',
    fromZone: 'woods',
    toZone: 'ironcrag',
    label: 'Ironcrag Foothills',
    x: 371,
    y: 190,
    targetX: 15,
    targetY: 96,
    direction: 'E',
  });
  z.addPortal({
    id: 'portal_woods_caldera',
    fromZone: 'woods',
    toZone: 'caldera',
    label: 'Ashen Caldera',
    x: 371,
    y: 88,
    targetX: 15,
    targetY: 190,
    direction: 'E',
  });

  // Instanced Structures, Multi-Room Dungeon, & Secret Fey Sanctum in Whispering Woods
  z.addBuilding({
    id: 'bldg_woods_tower',
    name: 'Timberwatch Ranger Tower',
    subtitle: 'Watchtower Outpost',
    kind: 'watchtower',
    interiorId: 'interior_woods_tower',
    zoneId: 'woods',
    overworldX: 296,
    overworldY: 108,
    doorX: 296,
    doorY: 110,
    interiorMap: createDungeonInteriorMap('woods', 'watchtower'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [148, 152, 134],
  });
  z.addBuilding({
    id: 'bldg_woods_warren',
    name: 'Hollowroot Warren',
    subtitle: 'Tier I Cavern Dungeon',
    kind: 'cave_grotto',
    interiorId: 'interior_woods_warren',
    zoneId: 'woods',
    overworldX: 96,
    overworldY: 128,
    doorX: 96,
    doorY: 130,
    interiorMap: createDungeonInteriorMap('woods', 'cavern'),
    spawnX: 10,
    spawnY: 18.2,
    exitDoorX: 10,
    exitDoorY: 20,
    ambientRgb: [96, 114, 108],
    isDungeon: true,
  });
  z.addBuilding({
    id: 'bldg_woods_secret',
    name: 'Starlight Sanctum',
    subtitle: 'Secret Sylvan Vault',
    kind: 'secret_sanctum',
    interiorId: 'interior_woods_secret',
    zoneId: 'woods',
    overworldX: 62,
    overworldY: 44,
    doorX: 62,
    doorY: 46,
    interiorMap: createDungeonInteriorMap('woods', 'sanctum'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [128, 168, 178],
    isSecret: true,
    discovered: false,
  });

  // Interior chests & resource nodes for Woods structures/dungeons
  z.nodes.push(
    {
      id: 'chest_woods_tower',
      kind: 'treasure_chest',
      name: 'Ranger Tower Footlocker',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
      interiorId: 'interior_woods_tower',
      lockDifficulty: 1,
      unlocked: false,
    },
    {
      id: 'herb_woods_tower',
      kind: 'herb_patch',
      name: 'Dried Moonleaf Bundle',
      x: 11,
      y: 6,
      hp: 15,
      maxHp: 15,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: false,
      interiorId: 'interior_woods_tower',
    },
    {
      id: 'chest_warren_boss',
      kind: 'treasure_chest',
      name: 'Hollowroot Alpha Hoard',
      x: 10,
      y: 2,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
      interiorId: 'interior_woods_warren',
      lockDifficulty: 2,
      unlocked: false,
    },
    {
      id: 'herb_warren_west',
      kind: 'herb_patch',
      name: 'Cavern Moonleaf',
      x: 3,
      y: 11,
      hp: 15,
      maxHp: 15,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: false,
      interiorId: 'interior_woods_warren',
    },
    {
      id: 'ore_warren_east',
      kind: 'ore_copper',
      name: 'Rootbound Copper Vein',
      x: 17,
      y: 10,
      hp: 30,
      maxHp: 30,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
      interiorId: 'interior_woods_warren',
    },
    {
      id: 'chest_woods_secret',
      kind: 'treasure_chest',
      name: 'Fey Starlight Coffer',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
      interiorId: 'interior_woods_secret',
      lockDifficulty: 2,
      unlocked: false,
    },
    {
      id: 'herb_woods_secret',
      kind: 'herb_patch',
      name: 'Luminous Starleaf',
      x: 3,
      y: 7,
      hp: 15,
      maxHp: 15,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: false,
      interiorId: 'interior_woods_secret',
    }
  );
  // Reserve tiles inside secret enclosure & dungeon doorways before random scatter
  for (let sy = 38; sy <= 56; sy++) {
    for (let sx = 54; sx <= 70; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 106; sy <= 114; sy++) {
    for (let sx = 292; sx <= 300; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 126; sy <= 134; sy++) {
    for (let sx = 92; sx <= 100; sx++) z.markOcc(sx, sy);
  }

  // Fixed Shrine, Waystones, Brook Braziers, & Treasure Chests
  z.nodes.push(
    {
      id: 'node_shrine_woods',
      kind: 'shrine',
      name: 'Ancient Grove Shrine',
      x: 190,
      y: 52,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
    },
    {
      id: 'waystone_woods_north',
      kind: 'waystone',
      name: 'Northern Grove Waystone',
      x: 222,
      y: 98,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
    },
    {
      id: 'waystone_woods_west',
      kind: 'waystone',
      name: 'Mossbrook Waystone',
      x: 48,
      y: 186,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
    },
    {
      id: 'lantern_woods_brook_1',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 187,
      y: 162,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
    },
    {
      id: 'lantern_woods_brook_2',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 193,
      y: 170,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
    }
  );
  z.markOcc(190, 52);
  z.markOcc(222, 98);
  z.markOcc(48, 186);
  z.markOcc(187, 162);
  z.markOcc(193, 170);

  const woodsChests: [string, string, number, number][] = [
    ['chest_woods_west', 'Mossbound Chest', 36, 98],
    ['chest_woods_deep', 'Elder Bough Cache', 112, 34],
    ['chest_woods_east', 'Ranger Cache', 316, 48],
    ['chest_woods_south', 'Briarwood Coffer', 44, 312],
  ];
  for (const [id, name, x, y] of woodsChests) {
    z.nodes.push({
      id,
      kind: 'treasure_chest',
      name,
      x,
      y,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'woods',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  z.npcs.push(
    {
      id: 'npc_healer_wandering_1',
      name: 'Wandering Healer Galen',
      role: 'Healer',
      x: 180,
      y: 228,
      homeX: 180,
      homeY: 228,
      patrolRadius: 6,
      facing: 'S',
      shirtColor: '#cbd5e1',
      hairColor: '#c9cdd4',
      skinColor: '#dfb08c',
      zoneId: 'woods',
    },
    {
      id: 'npc_yara_woods',
      name: 'Trapper Yara',
      role: 'Merchant',
      x: 186,
      y: 174,
      homeX: 186,
      homeY: 174,
      patrolRadius: 1.4,
      facing: 'S',
      shirtColor: '#2d5c3b',
      hairColor: '#5c2c16',
      skinColor: '#d9a47e',
      opensMarket: 'armory',
      zoneId: 'woods',
    },
    {
      id: 'npc_kaelen_woods',
      name: 'Watch-Scout Kaelen',
      role: 'Scout',
      x: 6.5,
      y: 6.5,
      homeX: 6.5,
      homeY: 6.5,
      patrolRadius: 1.3,
      facing: 'S',
      shirtColor: '#2b4d34',
      hairColor: '#4a3222',
      skinColor: '#d69d76',
      interiorId: 'interior_woods_tower',
      zoneId: 'woods',
    }
  );
  z.markOcc(186, 174);

  z.landmarks.push(
    { id: 'lm_brook_crossing', name: 'Whispering Brook Bridge', x: 190, y: 166, radius: 14, biome: 'woods', discovered: false },
    { id: 'lm_shrine', name: 'Ancient Grove Shrine', x: 190, y: 52, radius: 15, biome: 'woods', discovered: false },
    { id: 'lm_timberwatch', name: 'Timberwatch Ranger Tower', x: 296, y: 108, radius: 15, biome: 'woods', discovered: false },
    { id: 'lm_hollowroot', name: 'Hollowroot Warren', x: 96, y: 128, radius: 14, biome: 'woods', discovered: false },
    { id: 'lm_mossbrook', name: 'Mossbrook Crossing', x: 48, y: 188, radius: 14, biome: 'woods', discovered: false },
    { id: 'lm_secret_sylvan', name: 'Sylvan Starlight Alcove', x: 62, y: 48, radius: 9, biome: 'woods', discovered: false, isSecret: true, interiorId: 'interior_woods_secret' }
  );

  // Dense woodland trees & herbs (~4,200 nodes)
  let count = 1;
  for (let i = 0; i < 6200; i++) {
    const x = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    const y = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    if (!z.isClear(x, y)) continue;
    const r = rand();
    if (r < 0.56) {
      z.nodes.push({
        id: `node_w_${count++}`,
        kind: 'tree_oak',
        name: 'Oak Tree',
        x,
        y,
        hp: 30,
        maxHp: 30,
        respawnTimer: 0,
        biome: 'woods',
        blocksMovement: true,
      });
    } else if (r < 0.8) {
      z.nodes.push({
        id: `node_w_${count++}`,
        kind: 'tree_yew',
        name: 'Yew Tree',
        x,
        y,
        hp: 48,
        maxHp: 48,
        respawnTimer: 0,
        biome: 'woods',
        blocksMovement: true,
      });
    } else {
      z.nodes.push({
        id: `node_w_${count++}`,
        kind: 'herb_patch',
        name: 'Moonleaf Patch',
        x,
        y,
        hp: 15,
        maxHp: 15,
        respawnTimer: 0,
        biome: 'woods',
        blocksMovement: false,
      });
    }
    z.markOcc(x, y);
  }

  // Timber Wolves scattered across the woods
  const wolfCoords: [number, number][] = [
    [138, 304], [242, 308], [94, 268], [286, 262], [62, 224], [312, 224],
    [128, 198], [246, 174], [96, 134], [282, 132], [58, 92], [326, 98],
    [146, 94], [234, 62], [84, 48], [296, 44], [192, 118], [46, 326], [332, 318],
  ];
  wolfCoords.forEach(([ax, ay]) => {
    z.spawnEnemy('wolf', 'Timber Wolf', ax, ay, 52, 8, 2.75, ['cured_hide', 'arcane_herb', 'roasted_venison'], [7, 16]);
    z.spawnEnemy('wolf', 'Timber Wolf', ax + 4, ay - 3, 52, 8, 2.75, ['cured_hide', 'arcane_herb', 'roasted_venison'], [7, 16]);
  });

  // Hostile Bramble Husk-Drifters (Fantastical Forest Creatures) in deeper glades
  const spriteCoords: [number, number][] = [
    [76, 112], [156, 72], [246, 84], [316, 128], [64, 276], [298, 288], [116, 48], [268, 42],
  ];
  for (const [sx, sy] of spriteCoords) {
    z.spawnEnemy('thorn_sprite', 'Bramble Husk-Drifter', sx, sy, 66, 11, 2.25, ['oak_timber', 'yew_timber', 'arcane_herb', 'wild_berries'], [10, 22]);
  }

  // Friendly Forest Wildlife & Fae
  const woodsFriendly: [Enemy['kind'], string, number, number, number][] = [
    ['lumimoth', 'Moonlight Flutterwing', 184, 338, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 196, 294, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 178, 152, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 202, 68, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 98, 184, 1.5],
    ['lumimoth', 'Moonlight Flutterwing', 274, 186, 1.5],
    ['fox', 'Red Fox', 162, 314, 2.35],
    ['fox', 'Red Fox', 224, 258, 2.35],
    ['fox', 'Red Fox', 112, 212, 2.35],
    ['fox', 'Red Fox', 262, 148, 2.35],
    ['moss_turtle', 'Mossback River Tortoise', 168, 160, 0.85],
    ['moss_turtle', 'Mossback River Tortoise', 214, 162, 0.85],
    ['moss_turtle', 'Mossback River Tortoise', 142, 74, 0.85],
    ['star_fawn', 'Starlight Kirin-Fawn', 182, 58, 2.1],
    ['star_fawn', 'Starlight Kirin-Fawn', 200, 60, 2.1],
    ['star_fawn', 'Starlight Kirin-Fawn', 292, 112, 2.1],
  ];
  for (const [kind, name, cx, cy, spd] of woodsFriendly) {
    const isSpirit = kind === 'star_fawn' || kind === 'lumimoth';
    const defDmg = kind === 'fox' || kind === 'star_fawn' ? 5 : 0;
    z.spawnEnemy(
      kind,
      name,
      cx,
      cy,
      32,
      defDmg,
      spd,
      isSpirit ? ['arcane_herb', 'mana_potion'] : ['cured_hide', 'wild_berries'],
      [1, 4],
      false,
      {
        disposition: 'friendly',
        wanderRadius: 5.5,
      }
    );
  }

  // Neutral Woodland Stags & Briarback Boars
  const woodsStags: [number, number][] = [
    [154, 246], [234, 212], [74, 168], [296, 162], [174, 118], [218, 92],
  ];
  for (const [sx, sy] of woodsStags) {
    z.spawnEnemy('stag', 'Crown Stag', sx, sy, 62, 10, 2.6, ['roasted_venison', 'cured_hide', 'wild_berries'], [5, 12], false, {
      disposition: 'neutral',
      wanderRadius: 6,
    });
  }
  const woodsBoars: [number, number][] = [
    [118, 284], [268, 288], [148, 146], [254, 118], [84, 218], [308, 206],
  ];
  for (const [bx, by] of woodsBoars) {
    z.spawnEnemy('boar', 'Briarback Boar', bx, by, 68, 12, 2.4, ['roasted_venison', 'cured_hide'], [7, 15], false, {
      disposition: 'neutral',
      wanderRadius: 5,
    });
  }

  // Hollowroot Warren Dungeon Interior Enemies & Starlight Sanctum Creature
  z.spawnEnemy('wolf', 'Warren Pack-Wolf', 4, 10, 56, 9, 2.75, ['cured_hide', 'roasted_venison'], [8, 16], false, {
    interiorId: 'interior_woods_warren',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('thorn_sprite', 'Hollowroot Creeper', 16, 10, 68, 11, 2.2, ['yew_timber', 'fey_dust', 'arcane_herb'], [12, 24], false, {
    interiorId: 'interior_woods_warren',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('wolf', 'Cave Timber Stalker', 10, 9, 64, 10, 2.8, ['cured_hide', 'arcane_herb', 'healing_potion'], [10, 20], false, {
    interiorId: 'interior_woods_warren',
    wanderRadius: 2.5,
  });
  z.spawnEnemy('wolf', 'Elderroot Alpha', 10, 4, 165, 14, 2.85, ['cured_hide', 'fey_dust', 'treasure_map', 'mana_potion'], [35, 65], true, {
    interiorId: 'interior_woods_warren',
    wanderRadius: 2.0,
  });
  z.spawnEnemy('star_fawn', 'Sanctum Kirin-Fawn', 7, 7, 38, 6, 1.9, ['fey_dust', 'arcane_herb'], [4, 9], false, {
    disposition: 'friendly',
    interiorId: 'interior_woods_secret',
    wanderRadius: 2.5,
  });

  // Named Elite Quarry of Whispering Woods
  z.spawnEnemy(
    'wolf',
    'Fenris the Gloom-Fang',
    82,
    74,
    175,
    17,
    2.85,
    ['elderwood_venison_stew', 'fey_dust', 'treasure_map', 'silken_snare'],
    [42, 72],
    false,
    {
      wanderRadius: 4.5,
      isElite: true,
      eliteId: 'elite_fenris_alpha',
      eliteTitle: 'Apex Terror of Whispering Woods',
    }
  );

  return z.build();
}

function generateIroncragZone(rand: () => number): ZoneData {
  const { tiles, biomes } = createBlankBiomeGrid(
    'ironcrag',
    (_x, _y, r) => (r < 0.66 ? 'stone' : 'dirt'),
    rand
  );

  // Roads linking West Valenford Gate, NW Woods Trail, Eastern Watch, North Caldera, South Ruins, & Stockade
  carveWindingRoad(tiles, 9, 190, 336, 190, 0.9);
  carveWindingRoad(tiles, 9, 96, 190, 190, 1.7);
  carveWindingRoad(tiles, 190, 190, 190, 9, 2.4);
  carveWindingRoad(tiles, 190, 190, 190, 371, 3.1);
  carveWindingRoad(tiles, 210, 190, 285, 136, 3.8);

  // Bandit Stockade Palisade (275..295, 128..144)
  for (let x = 275; x <= 295; x++) {
    if (Math.abs(x - 285) > 2) {
      tiles[128][x] = 'wall';
      tiles[144][x] = 'wall';
    }
  }
  for (let y = 128; y <= 144; y++) {
    if (Math.abs(y - 136) > 2) {
      tiles[y][275] = 'wall';
      tiles[y][295] = 'wall';
    }
  }
  // Freshwater Highland Springs (Crossroads Spring & Eastern Ridge Spring)
  for (let y = 194; y <= 197; y++) {
    for (let x = 175; x <= 178; x++) tiles[y][x] = 'water';
  }
  for (let y = 184; y <= 186; y++) {
    for (let x = 342; x <= 344; x++) tiles[y][x] = 'water';
  }
  // Highland Camp clearing pad for Durn & Outdoor Anvil
  for (let y = 182; y <= 186; y++) {
    for (let x = 193; x <= 197; x++) {
      if (tiles[y][x] === 'wall') tiles[y][x] = 'stone';
    }
  }
  // Secret Hidden Smuggler Vault enclosure in southwest Ironcrag
  carveSecretEnclosure(tiles, 60, 310, 'stone', 'E');
  addBorderWalls(tiles);

  const z = createZoneBuilder('ironcrag', tiles, biomes, rand);

  // Ironcrag Structures, Mineshaft Dungeon & Secret Smuggler Vault
  z.addBuilding({
    id: 'bldg_ironcrag_tower',
    name: 'Eastern Watchtower',
    subtitle: 'Highland Garrison',
    kind: 'watchtower',
    interiorId: 'interior_ironcrag_tower',
    zoneId: 'ironcrag',
    overworldX: 336,
    overworldY: 194,
    doorX: 336,
    doorY: 196,
    interiorMap: createDungeonInteriorMap('ironcrag', 'watchtower'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [152, 140, 128],
  });
  z.addBuilding({
    id: 'bldg_ironcrag_mine',
    name: 'Collapsed Mithril Mineshaft',
    subtitle: 'Tier II Cavern Dungeon',
    kind: 'cave_grotto',
    interiorId: 'interior_ironcrag_mine',
    zoneId: 'ironcrag',
    overworldX: 108,
    overworldY: 66,
    doorX: 108,
    doorY: 68,
    interiorMap: createDungeonInteriorMap('ironcrag', 'cavern'),
    spawnX: 10,
    spawnY: 18.2,
    exitDoorX: 10,
    exitDoorY: 20,
    ambientRgb: [104, 118, 134],
    isDungeon: true,
  });
  z.addBuilding({
    id: 'bldg_ironcrag_secret',
    name: "Smuggler's Sealed Vault",
    subtitle: 'Secret Highland Cache',
    kind: 'secret_sanctum',
    interiorId: 'interior_ironcrag_secret',
    zoneId: 'ironcrag',
    overworldX: 60,
    overworldY: 308,
    doorX: 60,
    doorY: 310,
    interiorMap: createDungeonInteriorMap('ironcrag', 'sanctum'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [134, 152, 168],
    isSecret: true,
    discovered: false,
  });

  z.nodes.push(
    {
      id: 'node_bank_iron',
      kind: 'bank_chest',
      name: 'Outpost Courier Vault',
      x: 3,
      y: 5,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_tower',
    },
    {
      id: 'chest_iron_tower',
      kind: 'treasure_chest',
      name: 'Watchtower Armory Chest',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_tower',
      lockDifficulty: 1,
      unlocked: false,
    },
    {
      id: 'ore_mine_mithril_1',
      kind: 'ore_mithril',
      name: 'Deep Mithril Seam',
      x: 4,
      y: 10,
      hp: 70,
      maxHp: 70,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_mine',
    },
    {
      id: 'ore_mine_mithril_2',
      kind: 'ore_mithril',
      name: 'Deep Mithril Seam',
      x: 16,
      y: 10,
      hp: 70,
      maxHp: 70,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_mine',
    },
    {
      id: 'ore_mine_iron_1',
      kind: 'ore_iron',
      name: 'Gallery Iron Vein',
      x: 10,
      y: 9,
      hp: 45,
      maxHp: 45,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_mine',
    },
    {
      id: 'chest_iron_mine_boss',
      kind: 'treasure_chest',
      name: 'Collapsed Shaft Treasury',
      x: 10,
      y: 2,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_mine',
      lockDifficulty: 2,
      unlocked: false,
    },
    {
      id: 'ore_iron_secret',
      kind: 'ore_mithril',
      name: 'Smuggled Mithril Cluster',
      x: 11,
      y: 6,
      hp: 70,
      maxHp: 70,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_secret',
    },
    {
      id: 'chest_iron_secret',
      kind: 'treasure_chest',
      name: 'Sealed Smuggler Strongbox',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
      interiorId: 'interior_ironcrag_secret',
      lockDifficulty: 3,
      unlocked: false,
    }
  );
  for (let sy = 302; sy <= 318; sy++) {
    for (let sx = 52; sx <= 68; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 64; sy <= 72; sy++) {
    for (let sx = 104; sx <= 112; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 192; sy <= 200; sy++) {
    for (let sx = 332; sx <= 340; sx++) z.markOcc(sx, sy);
  }

  z.addPortal({
    id: 'portal_iron_val',
    fromZone: 'ironcrag',
    toZone: 'valenford',
    label: 'Town of Valenford',
    x: 9,
    y: 190,
    targetX: 365,
    targetY: 190,
    direction: 'W',
  });
  z.addPortal({
    id: 'portal_iron_woods',
    fromZone: 'ironcrag',
    toZone: 'woods',
    label: 'Whispering Woods',
    x: 9,
    y: 96,
    targetX: 365,
    targetY: 190,
    direction: 'W',
  });
  z.addPortal({
    id: 'portal_iron_caldera',
    fromZone: 'ironcrag',
    toZone: 'caldera',
    label: 'Ashen Caldera',
    x: 190,
    y: 9,
    targetX: 190,
    targetY: 365,
    direction: 'N',
  });
  z.addPortal({
    id: 'portal_iron_ruins',
    fromZone: 'ironcrag',
    toZone: 'ruins',
    label: 'Haunted Ruins',
    x: 190,
    y: 371,
    targetX: 190,
    targetY: 15,
    direction: 'S',
  });

  // Waystones, Lanterns, Chests
  z.nodes.push(
    {
      id: 'waystone_ironcrag',
      kind: 'waystone',
      name: 'Ironcrag Crossroads Waystone',
      x: 186,
      y: 186,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
    },
    {
      id: 'waystone_east_ridge',
      kind: 'waystone',
      name: 'Eastern Ridge Waystone',
      x: 334,
      y: 186,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
    },
    {
      id: 'lantern_ironcrag_ws',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 194,
      y: 186,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
    },
    {
      id: 'node_anvil_ironcrag',
      kind: 'anvil_forge',
      name: 'Highland Camp Anvil',
      x: 196,
      y: 184,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
    }
  );
  z.markOcc(186, 186);
  z.markOcc(334, 186);
  z.markOcc(194, 186);
  z.markOcc(196, 184);

  const ironChests: [string, string, number, number][] = [
    ['chest_stockade', 'Bandit Spoils Chest', 291, 134],
    ['chest_iron_east', 'Prospector Vault', 348, 224],
    ['chest_iron_south', 'Highland Miner Coffer', 86, 304],
  ];
  for (const [id, name, x, y] of ironChests) {
    z.nodes.push({
      id,
      kind: 'treasure_chest',
      name,
      x,
      y,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ironcrag',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  z.npcs.push(
    {
      id: 'npc_vane',
      name: 'Chief Vane',
      role: 'BanditChief',
      x: 285,
      y: 136,
      facing: 'W',
      shirtColor: '#692222',
      hairColor: '#2b1e16',
      skinColor: '#c68c63',
      questId: 'fractured_anvil',
      zoneId: 'ironcrag',
    },
    {
      id: 'npc_healer_ironcrag',
      name: 'Wandering Healer Dain',
      role: 'Healer',
      x: 168,
      y: 214,
      homeX: 168,
      homeY: 214,
      patrolRadius: 6,
      facing: 'N',
      shirtColor: '#cbd5e1',
      hairColor: '#5c5552',
      skinColor: '#dfb08c',
      zoneId: 'ironcrag',
    },
    {
      id: 'npc_durn_ironcrag',
      name: 'Prospector Durn',
      role: 'Merchant',
      x: 194,
      y: 183,
      homeX: 194,
      homeY: 183,
      patrolRadius: 1.4,
      facing: 'S',
      shirtColor: '#7c4d2b',
      hairColor: '#9ca3af',
      skinColor: '#c98e68',
      opensMarket: 'smith_supply',
      zoneId: 'ironcrag',
    }
  );
  z.markOcc(285, 136);
  z.markOcc(194, 183);

  z.landmarks.push(
    { id: 'lm_iron_crossroads', name: 'Ironcrag Crossroads', x: 190, y: 190, radius: 15, biome: 'ironcrag', discovered: false },
    { id: 'lm_stockade', name: 'Ironcrag Bandit Stockade', x: 285, y: 136, radius: 16, biome: 'ironcrag', discovered: false },
    { id: 'lm_east_ridge', name: 'Eastern Watchtower', x: 336, y: 194, radius: 15, biome: 'ironcrag', discovered: false },
    { id: 'lm_mithril_mine', name: 'Collapsed Mithril Mineshaft', x: 108, y: 66, radius: 14, biome: 'ironcrag', discovered: false },
    { id: 'lm_secret_iron_vault', name: 'Hidden Smuggler Vault', x: 60, y: 310, radius: 9, biome: 'ironcrag', discovered: false, isSecret: true, interiorId: 'interior_ironcrag_secret' }
  );

  // Rich ore veins across Ironcrag (~3,800 nodes)
  let count = 1;
  for (let i = 0; i < 5500; i++) {
    const x = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    const y = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    if (x >= 273 && x <= 297 && y >= 126 && y <= 146) continue;
    if (!z.isClear(x, y)) continue;
    const r = rand();
    if (r < 0.42) {
      z.nodes.push({
        id: `node_ir_${count++}`,
        kind: 'ore_copper',
        name: 'Copper Vein',
        x,
        y,
        hp: 32,
        maxHp: 32,
        respawnTimer: 0,
        biome: 'ironcrag',
        blocksMovement: true,
      });
    } else if (r < 0.82) {
      z.nodes.push({
        id: `node_ir_${count++}`,
        kind: 'ore_iron',
        name: 'Iron Vein',
        x,
        y,
        hp: 45,
        maxHp: 45,
        respawnTimer: 0,
        biome: 'ironcrag',
        blocksMovement: true,
      });
    } else {
      z.nodes.push({
        id: `node_ir_${count++}`,
        kind: 'ore_mithril',
        name: 'Mithril Vein',
        x,
        y,
        hp: 70,
        maxHp: 70,
        respawnTimer: 0,
        biome: 'ironcrag',
        blocksMovement: true,
      });
    }
    z.markOcc(x, y);
  }

  // Bandits & Crag Golems
  const banditCoords: [number, number][] = [
    [68, 174], [96, 212], [124, 146], [148, 224], [224, 162], [248, 218],
    [276, 132], [292, 138], [282, 142], [262, 112], [318, 152], [336, 212],
    [348, 178], [134, 68], [248, 62], [86, 286], [234, 294], [312, 298],
  ];
  banditCoords.forEach(([ax, ay], idx) => {
    const isMelee = idx % 2 === 0;
    z.spawnEnemy(
      isMelee ? 'bandit' : 'bandit_archer',
      isMelee ? 'Ironcrag Raider' : 'Ironcrag Crossbowman',
      ax,
      ay,
      isMelee ? 78 : 62,
      isMelee ? 13 : 11,
      isMelee ? 2.3 : 2.1,
      isMelee ? ['iron_ore', 'coal', 'dwarven_coal', 'bandage', 'trail_rations'] : ['cured_hide', 'copper_ingot', 'dwarven_coal', 'spring_waterskin'],
      isMelee ? [16, 34] : [14, 29]
    );
    if (idx % 3 === 0) {
      z.spawnEnemy(
        'bandit_archer',
        'Ironcrag Crossbowman',
        ax + 3,
        ay + 3,
        62,
        11,
        2.1,
        ['cured_hide', 'copper_ingot', 'dwarven_coal', 'trail_rations'],
        [14, 29]
      );
    }
  });
  const ironGolems: [number, number][] = [[218, 48], [324, 68], [142, 42]];
  ironGolems.forEach(([gx, gy]) => {
    z.spawnEnemy(
      'golem',
      'Ironcrag Stone Golem',
      gx,
      gy,
      135,
      19,
      1.5,
      ['iron_ingot', 'mithril_ore', 'coal'],
      [24, 48]
    );
  });

  // Highland Wildlife (Friendly Hares, Neutral Crag Rams, Boars & Prism-Tail Vulpines)
  const ironHares: [number, number][] = [[42, 182], [64, 206], [82, 148], [134, 184]];
  for (const [hx, hy] of ironHares) {
    z.spawnEnemy('hare', 'Crag Hare', hx, hy, 28, 0, 2.2, ['cured_hide', 'wild_berries'], [1, 3], false, {
      disposition: 'friendly',
      wanderRadius: 5,
    });
  }
  const ironRams: [number, number][] = [
    [108, 118], [164, 142], [206, 224], [268, 246], [308, 198], [178, 294], [294, 78],
  ];
  for (const [rx, ry] of ironRams) {
    z.spawnEnemy('ram', 'Highland Crag Ram', rx, ry, 76, 13, 2.45, ['cured_hide', 'roasted_venison', 'iron_ore'], [8, 18], false, {
      disposition: 'neutral',
      wanderRadius: 5.5,
    });
  }
  const ironBoars: [number, number][] = [[56, 242], [136, 268], [218, 298], [332, 264]];
  for (const [bx, by] of ironBoars) {
    z.spawnEnemy('boar', 'Briarback Boar', bx, by, 72, 13, 2.4, ['roasted_venison', 'cured_hide'], [8, 16], false, {
      disposition: 'neutral',
      wanderRadius: 5,
    });
  }
  const crystalFoxes: [number, number][] = [[162, 68], [238, 72], [322, 112], [212, 128], [116, 312]];
  for (const [fx, fy] of crystalFoxes) {
    z.spawnEnemy('crystal_fox', 'Prism-Tail Vulpine', fx, fy, 84, 14, 2.65, ['mithril_ore', 'arcane_herb', 'mana_potion'], [14, 28], false, {
      disposition: 'neutral',
      wanderRadius: 5.5,
    });
  }

  // Collapsed Mithril Mineshaft Interior Enemies & Secret Vault Creature
  z.spawnEnemy('bandit', 'Shaft Looter', 4, 10, 82, 13, 2.3, ['iron_ore', 'coal', 'healing_potion'], [16, 32], false, {
    interiorId: 'interior_ironcrag_mine',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('bandit_archer', 'Shaft Crossbowman', 16, 10, 66, 12, 2.1, ['copper_ingot', 'trail_rations', 'treasure_map'], [16, 30], false, {
    interiorId: 'interior_ironcrag_mine',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('golem', 'Deep-Vein Stone Golem', 10, 10, 140, 18, 1.5, ['iron_ingot', 'mithril_ore', 'coal'], [24, 48], false, {
    interiorId: 'interior_ironcrag_mine',
    wanderRadius: 2.4,
  });
  z.spawnEnemy('golem', 'Mithril Core Colossus', 10, 4, 215, 22, 1.65, ['mithril_ingot', 'mithril_ore', 'treasure_map', 'coal'], [55, 95], true, {
    interiorId: 'interior_ironcrag_mine',
    wanderRadius: 2.0,
  });
  z.spawnEnemy('crystal_fox', 'Vault Prism-Vulpine', 7, 7, 80, 13, 2.5, ['mithril_ore', 'mana_potion'], [14, 26], false, {
    disposition: 'neutral',
    interiorId: 'interior_ironcrag_secret',
    wanderRadius: 2.4,
  });

  // Named Elite Quarry of Ironcrag Foothills
  z.spawnEnemy(
    'golem',
    'Grimjaw the Mithril-Breaker',
    168,
    46,
    240,
    23,
    1.6,
    ['mithril_ingot', 'ironcrag_miner_stout', 'blank_runestone', 'treasure_map'],
    [58, 96],
    false,
    {
      wanderRadius: 4.0,
      isElite: true,
      eliteId: 'elite_grimjaw_golem',
      eliteTitle: 'Runed Colossus of Ironcrag',
    }
  );

  return z.build();
}

function generateCoastZone(rand: () => number): ZoneData {
  const { tiles, biomes } = createBlankBiomeGrid(
    'coast',
    (x, y, r) => {
      const coastLine = 276 + Math.sin(x * 0.045) * 11 + Math.cos(x * 0.02) * 6;
      if (y > coastLine) return 'water';
      if (y > coastLine - 24) return 'sand';
      if (y > coastLine - 48) return r < 0.52 ? 'sand' : 'grass';
      return r < 0.8 ? 'grass' : 'dirt';
    },
    rand
  );

  // Silverwind River entering from NW and meeting the bay
  for (let x = 3; x < 164; x++) {
    const ry = Math.round(138 + Math.sin(x * 0.06) * 7);
    for (let dy = -1; dy <= 1; dy++) tiles[ry + dy][x] = 'water';
  }

  // Harbor Road, Pier, Smuggler's Cove Trail & East Ruins Road
  carveWindingRoad(tiles, 190, 9, 190, 272, 1.1);
  carveWindingRoad(tiles, 190, 190, 371, 190, 1.9);
  carveWindingRoad(tiles, 190, 252, 48, 252, 2.5, 'sand');
  for (let y = 266; y <= 328; y++) {
    tiles[y][189] = 'bridge';
    tiles[y][190] = 'bridge';
  }
  carveSecretEnclosure(tiles, 336, 224, 'sand', 'W');
  addBorderWalls(tiles);

  const z = createZoneBuilder('coast', tiles, biomes, rand);

  z.addPortal({
    id: 'portal_coast_val',
    fromZone: 'coast',
    toZone: 'valenford',
    label: 'Town of Valenford',
    x: 190,
    y: 9,
    targetX: 190,
    targetY: 365,
    direction: 'N',
  });
  z.addPortal({
    id: 'portal_coast_ruins',
    fromZone: 'coast',
    toZone: 'ruins',
    label: 'Haunted Ruins',
    x: 371,
    y: 190,
    targetX: 15,
    targetY: 190,
    direction: 'E',
  });

  // Sunlit Harbor Chandlery + Cliffside Tidewatch + Sunken Sea-Cavern + Secret Tidecaller Grotto
  z.addBuilding({
    id: 'bldg_harbor',
    name: 'Sunlit Harbor Chandlery',
    kind: 'harbor',
    interiorId: 'interior_harbor',
    zoneId: 'coast',
    overworldX: 183,
    overworldY: 264,
    doorX: 183,
    doorY: 266,
    interiorMap: createInteriorMap(13, 13, 'wood_floor', null, 'coast'),
    spawnX: 6,
    spawnY: 10.2,
    exitDoorX: 6,
    exitDoorY: 12,
    ambientRgb: [166, 156, 140],
  });
  z.addBuilding({
    id: 'bldg_coast_tower',
    name: 'Cliffside Tidewatch Tower',
    subtitle: 'Coastal Lighthouse',
    kind: 'watchtower',
    interiorId: 'interior_coast_tower',
    zoneId: 'coast',
    overworldX: 292,
    overworldY: 166,
    doorX: 292,
    doorY: 168,
    interiorMap: createDungeonInteriorMap('coast', 'watchtower'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [158, 166, 174],
  });
  z.addBuilding({
    id: 'bldg_coast_cavern',
    name: 'Sunken Sea-Cavern',
    subtitle: 'Tier I Grotto Dungeon',
    kind: 'cave_grotto',
    interiorId: 'interior_coast_cavern',
    zoneId: 'coast',
    overworldX: 64,
    overworldY: 212,
    doorX: 64,
    doorY: 214,
    interiorMap: createDungeonInteriorMap('coast', 'cavern'),
    spawnX: 10,
    spawnY: 18.2,
    exitDoorX: 10,
    exitDoorY: 20,
    ambientRgb: [96, 134, 148],
    isDungeon: true,
  });
  z.addBuilding({
    id: 'bldg_coast_secret',
    name: 'Tidecaller Sanctum',
    subtitle: 'Secret Sea Grotto',
    kind: 'secret_sanctum',
    interiorId: 'interior_coast_secret',
    zoneId: 'coast',
    overworldX: 336,
    overworldY: 222,
    doorX: 336,
    doorY: 224,
    interiorMap: createDungeonInteriorMap('coast', 'sanctum'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [118, 168, 182],
    isSecret: true,
    discovered: false,
  });

  z.nodes.push(
    {
      id: 'node_bank_coast',
      kind: 'bank_chest',
      name: 'Harbor Courier Vault',
      x: 3,
      y: 5,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
      interiorId: 'interior_coast_tower',
    },
    {
      id: 'chest_coast_tower',
      kind: 'treasure_chest',
      name: 'Tidewatch Mariner Chest',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
      interiorId: 'interior_coast_tower',
      lockDifficulty: 1,
      unlocked: false,
    },
    {
      id: 'chest_coast_cavern_boss',
      kind: 'treasure_chest',
      name: 'Sunken Smuggler Hoard',
      x: 10,
      y: 2,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
      interiorId: 'interior_coast_cavern',
      lockDifficulty: 2,
      unlocked: false,
    },
    {
      id: 'ore_coast_cavern',
      kind: 'ore_copper',
      name: 'Brine Copper Vein',
      x: 4,
      y: 10,
      hp: 32,
      maxHp: 32,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
      interiorId: 'interior_coast_cavern',
    },
    {
      id: 'herb_coast_cavern',
      kind: 'herb_patch',
      name: 'Sea-Mist Moonleaf',
      x: 16,
      y: 10,
      hp: 15,
      maxHp: 15,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: false,
      interiorId: 'interior_coast_cavern',
    },
    {
      id: 'chest_coast_secret',
      kind: 'treasure_chest',
      name: 'Tidecaller Pearl Coffer',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
      interiorId: 'interior_coast_secret',
      lockDifficulty: 2,
      unlocked: false,
    }
  );
  for (let sy = 216; sy <= 232; sy++) {
    for (let sx = 328; sx <= 344; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 210; sy <= 218; sy++) {
    for (let sx = 60; sx <= 68; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 164; sy <= 172; sy++) {
    for (let sx = 288; sx <= 296; sx++) z.markOcc(sx, sy);
  }

  z.nodes.push(
    {
      id: 'waystone_coast',
      kind: 'waystone',
      name: 'Harbor Waystone',
      x: 185,
      y: 250,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
    },
    {
      id: 'waystone_cove',
      kind: 'waystone',
      name: 'Western Cove Waystone',
      x: 56,
      y: 244,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
    },
    {
      id: 'lantern_pier_w',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 187,
      y: 268,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
    },
    {
      id: 'lantern_pier_e',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 193,
      y: 268,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
    },
    {
      id: 'node_anvil_coast',
      kind: 'anvil_forge',
      name: 'Harbor Pier Anvil',
      x: 179,
      y: 246,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
    }
  );
  z.markOcc(185, 250);
  z.markOcc(56, 244);
  z.markOcc(187, 268);
  z.markOcc(193, 268);
  z.markOcc(179, 246);

  const coastChests: [string, string, number, number][] = [
    ['chest_cove', "Smuggler's Strongbox", 42, 252],
    ['chest_coast_east', 'Driftwood Chest', 318, 256],
    ['chest_pier', 'Mariner Lockbox', 190, 324],
  ];
  for (const [id, name, x, y] of coastChests) {
    z.nodes.push({
      id,
      kind: 'treasure_chest',
      name,
      x,
      y,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  z.npcs.push(
    {
      id: 'npc_corin',
      name: 'Mariner Corin',
      role: 'Merchant',
      x: 6,
      y: 4,
      homeX: 6,
      homeY: 4,
      patrolRadius: 1.2,
      facing: 'S',
      shirtColor: '#28456c',
      hairColor: '#8c2d19',
      skinColor: '#c68c63',
      opensMarket: 'armory',
      interiorId: 'interior_harbor',
      zoneId: 'coast',
    },
    {
      id: 'npc_mirella_coast',
      name: 'Tide-Watch Mirella',
      role: 'Scout',
      x: 7.5,
      y: 6.5,
      homeX: 7.5,
      homeY: 6.5,
      patrolRadius: 1.3,
      facing: 'S',
      shirtColor: '#244b73',
      hairColor: '#3b2416',
      skinColor: '#e2b594',
      interiorId: 'interior_coast_tower',
      zoneId: 'coast',
    },
    {
      id: 'npc_healer_wandering_4',
      name: 'Wandering Healer Bram',
      role: 'Healer',
      x: 172,
      y: 168,
      homeX: 172,
      homeY: 168,
      patrolRadius: 5,
      facing: 'S',
      shirtColor: '#cbd5e1',
      hairColor: '#5c5552',
      skinColor: '#dfb08c',
      zoneId: 'coast',
    }
  );

  z.landmarks.push(
    { id: 'lm_harbor', name: 'Sunlit Harbor Pier', x: 190, y: 274, radius: 16, biome: 'coast', discovered: false },
    { id: 'lm_smugglers', name: "Smuggler's Cove", x: 48, y: 252, radius: 15, biome: 'coast', discovered: false },
    { id: 'lm_tidewatch', name: 'Cliffside Tidewatch Tower', x: 292, y: 166, radius: 15, biome: 'coast', discovered: false },
    { id: 'lm_sea_cavern', name: 'Sunken Sea-Cavern', x: 64, y: 212, radius: 14, biome: 'coast', discovered: false },
    { id: 'lm_secret_tidepool', name: "Tidecaller's Hidden Grotto", x: 336, y: 224, radius: 9, biome: 'coast', discovered: false, isSecret: true, interiorId: 'interior_coast_secret' }
  );

  // Coastal Oaks & Moonleaf Herbs (~2,200 nodes on land)
  let count = 1;
  for (let i = 0; i < 4200; i++) {
    const x = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    const y = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    if (!z.isClear(x, y)) continue;
    const isTree = rand() < 0.65;
    z.nodes.push({
      id: `node_co_${count++}`,
      kind: isTree ? 'tree_oak' : 'herb_patch',
      name: isTree ? 'Coastal Oak' : 'Moonleaf Patch',
      x,
      y,
      hp: 24,
      maxHp: 24,
      respawnTimer: 0,
      biome: 'coast',
      blocksMovement: isTree,
    });
    z.markOcc(x, y);
  }

  // Coastal packs
  const coastWolfCoords: [number, number][] = [
    [92, 84], [288, 78], [72, 188], [306, 152], [112, 224], [268, 226], [62, 232],
  ];
  coastWolfCoords.forEach(([ax, ay]) => {
    z.spawnEnemy('wolf', 'Coastal Wolf', ax, ay, 54, 9, 2.75, ['cured_hide', 'arcane_herb', 'roasted_venison'], [8, 18]);
    z.spawnEnemy('wolf', 'Coastal Wolf', ax + 4, ay - 2, 54, 9, 2.75, ['cured_hide', 'arcane_herb', 'roasted_venison'], [8, 18]);
  });
  const coveBandits: [number, number][] = [[54, 246], [312, 242]];
  coveBandits.forEach(([ax, ay]) => {
    z.spawnEnemy('bandit', 'Cove Smuggler', ax, ay, 74, 12, 2.25, ['iron_ore', 'cured_hide', 'bandage', 'trail_rations', 'spring_waterskin'], [16, 32]);
  });

  // Coastal Friendly Wildlife (Harbor Gulls, Lantern Tide-Jells, Inland Hares)
  const coastFriendly: [Enemy['kind'], string, number, number, number][] = [
    ['seabird', 'Harbor Gull', 182, 258, 2.1],
    ['seabird', 'Harbor Gull', 198, 260, 2.1],
    ['seabird', 'Harbor Gull', 142, 264, 2.1],
    ['seabird', 'Harbor Gull', 238, 258, 2.1],
    ['seabird', 'Harbor Gull', 94, 256, 2.1],
    ['seabird', 'Harbor Gull', 292, 262, 2.1],
    ['jelly_wisp', 'Lantern Tide-Jell', 176, 268, 1.3],
    ['jelly_wisp', 'Lantern Tide-Jell', 206, 266, 1.3],
    ['jelly_wisp', 'Lantern Tide-Jell', 112, 266, 1.3],
    ['jelly_wisp', 'Lantern Tide-Jell', 262, 266, 1.3],
    ['jelly_wisp', 'Lantern Tide-Jell', 148, 148, 1.3],
    ['hare', 'Meadow Hare', 174, 82, 2.2],
    ['hare', 'Meadow Hare', 214, 122, 2.2],
    ['hare', 'Meadow Hare', 152, 184, 2.2],
  ];
  for (const [kind, name, cx, cy, spd] of coastFriendly) {
    const isJell = kind === 'jelly_wisp';
    z.spawnEnemy(
      kind,
      name,
      cx,
      cy,
      28,
      isJell ? 5 : 0,
      spd,
      isJell ? ['arcane_herb', 'mana_potion'] : ['cured_hide', 'wild_berries'],
      [1, 4],
      false,
      {
        disposition: 'friendly',
        wanderRadius: 6,
      }
    );
  }

  // Neutral Coastal Crabs, Reef-Drakes & Inland Stags
  const crabCoords: [number, number][] = [
    [74, 256], [122, 262], [164, 262], [218, 260], [254, 262], [298, 258], [336, 260], [98, 264],
  ];
  for (const [cx, cy] of crabCoords) {
    z.spawnEnemy('crab', 'Coral Sandcrab', cx, cy, 44, 8, 1.85, ['spring_waterskin', 'cured_hide', 'copper_ore'], [5, 13], false, {
      disposition: 'neutral',
      wanderRadius: 4.5,
    });
  }
  const reefDrakes: [number, number][] = [
    [136, 248], [244, 248], [86, 244], [304, 242], [114, 144],
  ];
  for (const [dx, dy] of reefDrakes) {
    z.spawnEnemy('tide_drake', 'Tidepool Reef-Drake', dx, dy, 68, 12, 2.35, ['spring_waterskin', 'arcane_herb', 'cured_hide'], [10, 22], false, {
      disposition: 'neutral',
      wanderRadius: 5,
    });
  }
  const coastStags: [number, number][] = [[148, 96], [232, 108], [268, 168], [108, 174]];
  for (const [sx, sy] of coastStags) {
    z.spawnEnemy('stag', 'Crown Stag', sx, sy, 58, 9, 2.55, ['roasted_venison', 'cured_hide'], [5, 11], false, {
      disposition: 'neutral',
      wanderRadius: 6,
    });
  }

  // Sunken Sea-Cavern Dungeon Enemies & Secret Grotto Tide-Jell
  z.spawnEnemy('crab', 'Cavern Coralback', 4, 10, 52, 9, 1.9, ['spring_waterskin', 'cured_hide'], [8, 16], false, {
    interiorId: 'interior_coast_cavern',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('bandit', 'Cavern Freebooter', 16, 10, 76, 12, 2.3, ['copper_ingot', 'spiced_cider', 'treasure_map'], [16, 30], false, {
    interiorId: 'interior_coast_cavern',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('tide_drake', 'Grotto Reef-Drake', 10, 10, 72, 13, 2.4, ['arcane_herb', 'mana_potion'], [12, 24], false, {
    interiorId: 'interior_coast_cavern',
    wanderRadius: 2.5,
  });
  z.spawnEnemy('tide_drake', 'Abyssal Tide-Drake', 10, 4, 175, 16, 2.5, ['arcane_herb', 'treasure_map', 'healing_potion'], [38, 70], true, {
    interiorId: 'interior_coast_cavern',
    wanderRadius: 2.0,
  });
  z.spawnEnemy('jelly_wisp', 'Sanctum Tide-Jell', 7, 7, 36, 5, 1.35, ['arcane_herb', 'mana_potion'], [4, 10], false, {
    disposition: 'friendly',
    interiorId: 'interior_coast_secret',
    wanderRadius: 2.2,
  });

  // Named Elite Quarry of Sunlit Coast
  z.spawnEnemy(
    'tide_drake',
    'Razortide the Reef Sovereign',
    316,
    236,
    195,
    19,
    2.45,
    ['sunlit_saffron_bisque', 'lure_mithril', 'treasure_map', 'fey_dust'],
    [48, 84],
    false,
    {
      wanderRadius: 4.5,
      isElite: true,
      eliteId: 'elite_razortide_drake',
      eliteTitle: 'Scourge of the Sunken Shoals',
    }
  );

  return z.build();
}

function generateCalderaZone(rand: () => number): ZoneData {
  const { tiles, biomes } = createBlankBiomeGrid(
    'caldera',
    (_x, _y, r) => (r < 0.72 ? 'ruins_floor' : 'stone'),
    rand
  );

  carveWindingRoad(tiles, 190, 371, 190, 184, 1.2);
  carveWindingRoad(tiles, 9, 190, 190, 184, 2.3);
  carveWindingRoad(tiles, 190, 184, 306, 82, 3.4);
  // Caldera Geothermal Condensation Oasis Spring
  for (let y = 196; y <= 199; y++) {
    for (let x = 174; x <= 177; x++) tiles[y][x] = 'water';
  }
  carveSecretEnclosure(tiles, 72, 296, 'ruins_floor', 'N');
  addBorderWalls(tiles);

  const z = createZoneBuilder('caldera', tiles, biomes, rand);

  z.addPortal({
    id: 'portal_cal_iron',
    fromZone: 'caldera',
    toZone: 'ironcrag',
    label: 'Ironcrag Foothills',
    x: 190,
    y: 371,
    targetX: 190,
    targetY: 15,
    direction: 'S',
  });
  z.addPortal({
    id: 'portal_cal_woods',
    fromZone: 'caldera',
    toZone: 'woods',
    label: 'Whispering Woods',
    x: 9,
    y: 190,
    targetX: 365,
    targetY: 88,
    direction: 'W',
  });

  z.addBuilding({
    id: 'bldg_caldera',
    name: 'Caldera Forge Outpost',
    kind: 'caldera_hut',
    interiorId: 'interior_caldera',
    zoneId: 'caldera',
    overworldX: 190,
    overworldY: 180,
    doorX: 190,
    doorY: 182,
    interiorMap: createInteriorMap(13, 13, 'forge_floor', null, 'caldera'),
    spawnX: 6,
    spawnY: 10.2,
    exitDoorX: 6,
    exitDoorY: 12,
    ambientRgb: [144, 120, 110],
  });
  z.addBuilding({
    id: 'bldg_caldera_tower',
    name: 'Ashen Watchtower',
    subtitle: 'Basalt Bastion',
    kind: 'watchtower',
    interiorId: 'interior_caldera_tower',
    zoneId: 'caldera',
    overworldX: 112,
    overworldY: 114,
    doorX: 112,
    doorY: 116,
    interiorMap: createDungeonInteriorMap('caldera', 'watchtower'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [152, 120, 108],
  });
  z.addBuilding({
    id: 'bldg_caldera_sanctum',
    name: 'Magma-Vein Sanctum',
    subtitle: 'Tier III Crypt Dungeon',
    kind: 'dungeon_crypt',
    interiorId: 'interior_caldera_sanctum',
    zoneId: 'caldera',
    overworldX: 306,
    overworldY: 76,
    doorX: 306,
    doorY: 78,
    interiorMap: createDungeonInteriorMap('caldera', 'crypt'),
    spawnX: 10,
    spawnY: 18.2,
    exitDoorX: 10,
    exitDoorY: 20,
    ambientRgb: [148, 96, 86],
    isDungeon: true,
  });
  z.addBuilding({
    id: 'bldg_caldera_secret',
    name: 'Forgotten Ember Shrine',
    subtitle: 'Secret Volcanic Vault',
    kind: 'secret_sanctum',
    interiorId: 'interior_caldera_secret',
    zoneId: 'caldera',
    overworldX: 72,
    overworldY: 294,
    doorX: 72,
    doorY: 296,
    interiorMap: createDungeonInteriorMap('caldera', 'sanctum'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [168, 124, 96],
    isSecret: true,
    discovered: false,
  });

  z.nodes.push(
    {
      id: 'chest_cal_tower',
      kind: 'treasure_chest',
      name: 'Ashen Bastion Strongbox',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_tower',
      lockDifficulty: 2,
      unlocked: false,
    },
    {
      id: 'ore_cal_sanctum_1',
      kind: 'ore_obsidian',
      name: 'Sanctum Obsidian Vein',
      x: 4,
      y: 10,
      hp: 85,
      maxHp: 85,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_sanctum',
    },
    {
      id: 'ore_cal_sanctum_2',
      kind: 'ore_mithril',
      name: 'Magma-Kissed Mithril',
      x: 16,
      y: 10,
      hp: 70,
      maxHp: 70,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_sanctum',
    },
    {
      id: 'chest_cal_sanctum_boss',
      kind: 'treasure_chest',
      name: 'Magma-Heart Reliquary',
      x: 10,
      y: 2,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_sanctum',
      lockDifficulty: 3,
      unlocked: false,
    },
    {
      id: 'shrine_cal_secret',
      kind: 'shrine',
      name: 'Ember Sanctum Font',
      x: 11,
      y: 6,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_secret',
    },
    {
      id: 'ore_cal_secret',
      kind: 'ore_obsidian',
      name: 'Pure Cinder Obsidian',
      x: 3,
      y: 6,
      hp: 85,
      maxHp: 85,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_secret',
    },
    {
      id: 'chest_cal_secret',
      kind: 'treasure_chest',
      name: 'Forgotten Ember Vault',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera_secret',
      lockDifficulty: 3,
      unlocked: false,
    }
  );
  for (let sy = 288; sy <= 304; sy++) {
    for (let sx = 64; sx <= 80; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 74; sy <= 82; sy++) {
    for (let sx = 302; sx <= 310; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 112; sy <= 120; sy++) {
    for (let sx = 108; sx <= 116; sx++) z.markOcc(sx, sy);
  }

  z.nodes.push(
    {
      id: 'node_anvil_caldera',
      kind: 'anvil_forge',
      name: 'Caldera Outpost Anvil',
      x: 4,
      y: 4,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera',
    },
    {
      id: 'node_bank_caldera',
      kind: 'bank_chest',
      name: 'Obsidian Post Vault',
      x: 9,
      y: 4,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
      interiorId: 'interior_caldera',
    },
    {
      id: 'waystone_caldera',
      kind: 'waystone',
      name: 'Caldera Rim Waystone',
      x: 184,
      y: 194,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
    },
    {
      id: 'lantern_caldera',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 195,
      y: 184,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
    }
  );
  z.markOcc(184, 194);
  z.markOcc(195, 184);

  const calChests: [string, string, number, number][] = [
    ['chest_caldera_rim', 'Obsidian Cask', 82, 86],
    ['chest_caldera', 'Volcanic Vault Chest', 316, 72],
    ['chest_caldera_south', 'Basalt Strongbox', 298, 294],
  ];
  for (const [id, name, x, y] of calChests) {
    z.nodes.push({
      id,
      kind: 'treasure_chest',
      name,
      x,
      y,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  z.npcs.push(
    {
      id: 'npc_borin',
      name: 'Hermit Smith Borin',
      role: 'Hermit',
      x: 7.5,
      y: 4.5,
      homeX: 7.5,
      homeY: 4.5,
      patrolRadius: 1.1,
      facing: 'S',
      shirtColor: '#4f3829',
      hairColor: '#c9cdd4',
      skinColor: '#dfb08c',
      opensForge: true,
      opensMarket: 'smith_supply',
      interiorId: 'interior_caldera',
      zoneId: 'caldera',
    },
    {
      id: 'npc_healer_wandering_3',
      name: 'Wandering Healer Lyssa',
      role: 'Healer',
      x: 168,
      y: 212,
      homeX: 168,
      homeY: 212,
      patrolRadius: 6,
      facing: 'E',
      shirtColor: '#cbd5e1',
      hairColor: '#8c2d19',
      skinColor: '#f2cbb0',
      zoneId: 'caldera',
    }
  );

  z.landmarks.push(
    { id: 'lm_caldera', name: 'Ashen Caldera Forge', x: 190, y: 184, radius: 16, biome: 'caldera', discovered: false },
    { id: 'lm_ashen_tower', name: 'Ashen Watchtower', x: 112, y: 114, radius: 15, biome: 'caldera', discovered: false },
    { id: 'lm_obsidian_crater', name: 'Magma-Vein Sanctum', x: 306, y: 78, radius: 15, biome: 'caldera', discovered: false },
    { id: 'lm_secret_caldera', name: 'Cinderheart Hollow', x: 72, y: 296, radius: 9, biome: 'caldera', discovered: false, isSecret: true, interiorId: 'interior_caldera_secret' }
  );

  // Mithril & Obsidian nodes across Caldera (~3,400 nodes)
  let count = 1;
  for (let i = 0; i < 5000; i++) {
    const x = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    const y = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    if (!z.isClear(x, y)) continue;
    const isMith = rand() < 0.48;
    z.nodes.push({
      id: `node_cal_${count++}`,
      kind: isMith ? 'ore_mithril' : 'ore_obsidian',
      name: isMith ? 'Mithril Vein' : 'Obsidian Spire',
      x,
      y,
      hp: isMith ? 70 : 85,
      maxHp: isMith ? 70 : 85,
      respawnTimer: 0,
      biome: 'caldera',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  const golemCoords: [number, number][] = [
    [96, 108], [268, 98], [312, 134], [242, 48], [134, 62], [326, 224],
    [276, 268], [116, 294], [64, 248], [246, 314], [148, 128], [298, 68],
  ];
  golemCoords.forEach(([ax, ay]) => {
    z.spawnEnemy(
      'golem',
      'Obsidian Crag Golem',
      ax,
      ay,
      145,
      21,
      1.5,
      ['iron_ingot', 'mithril_ore', 'obsidian_shard', 'coal'],
      [28, 55]
    );
  });

  // Hostile Scorchwing Caldera Drakes
  const wyvernCoords: [number, number][] = [
    [118, 152], [254, 158], [286, 98], [164, 78], [78, 198], [218, 276], [148, 308], [328, 184],
  ];
  for (const [wx, wy] of wyvernCoords) {
    z.spawnEnemy(
      'ash_wyvern',
      'Scorchwing Drake',
      wx,
      wy,
      118,
      18,
      2.45,
      ['obsidian_shard', 'coal', 'healing_potion', 'mithril_ore'],
      [22, 44]
    );
  }

  // Neutral Cinder-Scale Salamanders basking on basalt
  const salCoords: [number, number][] = [
    [176, 212], [208, 218], [134, 234], [242, 216], [112, 124], [248, 126], [186, 124], [292, 248],
  ];
  for (const [sx, sy] of salCoords) {
    z.spawnEnemy(
      'ember_salamander',
      'Cinder-Scale Salamander',
      sx,
      sy,
      86,
      15,
      2.3,
      ['coal', 'obsidian_shard', 'roasted_venison'],
      [14, 28],
      false,
      { disposition: 'neutral', wanderRadius: 5 }
    );
  }

  // Friendly Sanctuary Wisps near Outpost & Rim Waystone
  const calWisps: [number, number][] = [[182, 192], [196, 192], [184, 258]];
  for (const [wx, wy] of calWisps) {
    z.spawnEnemy('lantern_wisp', 'Sanctuary Wisp', wx, wy, 40, 6, 1.4, ['arcane_herb', 'mana_potion'], [2, 6], false, {
      disposition: 'friendly',
      wanderRadius: 4.5,
    });
  }

  // Magma-Vein Sanctum Dungeon Interior Enemies & Boss
  z.spawnEnemy('ember_salamander', 'Sanctum Salamander', 4, 10, 92, 15, 2.35, ['coal', 'obsidian_shard', 'wyvern_scale'], [18, 34], false, {
    interiorId: 'interior_caldera_sanctum',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('golem', 'Sanctum Obsidian Guard', 16, 10, 155, 21, 1.5, ['obsidian_shard', 'mithril_ore', 'coal'], [30, 56], false, {
    interiorId: 'interior_caldera_sanctum',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('ash_wyvern', 'Cinder Sanctum Drake', 10, 10, 128, 18, 2.4, ['obsidian_shard', 'wyvern_scale', 'healing_potion'], [24, 44], false, {
    interiorId: 'interior_caldera_sanctum',
    wanderRadius: 2.5,
  });
  z.spawnEnemy('ash_wyvern', 'Scorchwing Matriarch', 10, 4, 255, 24, 2.5, ['wyvern_scale', 'mithril_ingot', 'treasure_map', 'obsidian_shard'], [75, 130], true, {
    interiorId: 'interior_caldera_sanctum',
    wanderRadius: 2.0,
  });

  // Named Elite Quarry of Ashen Caldera
  z.spawnEnemy(
    'ash_wyvern',
    'Ignis the Cinder-Tyrant',
    274,
    88,
    280,
    25,
    2.55,
    ['caldera_cinder_chili', 'wyvern_scale', 'mithril_ingot', 'obsidian_shard'],
    [75, 125],
    false,
    {
      wanderRadius: 4.5,
      isElite: true,
      eliteId: 'elite_ignis_wyvern',
      eliteTitle: 'Winged Sovereign of the Rim',
    }
  );

  return z.build();
}

function generateRuinsZone(rand: () => number): ZoneData {
  const { tiles, biomes } = createBlankBiomeGrid(
    'ruins',
    (_x, _y, r) => (r < 0.64 ? 'ruins_floor' : 'stone'),
    rand
  );

  carveWindingRoad(tiles, 190, 9, 190, 174, 0.8);
  carveWindingRoad(tiles, 9, 190, 174, 190, 1.6);
  carveWindingRoad(tiles, 190, 206, 92, 286, 2.6);

  // Haunted Citadel Ruins in the center (174..206, 174..206)
  for (let x = 174; x <= 206; x++) {
    if (Math.abs(x - 190) > 2) {
      tiles[174][x] = 'wall';
      tiles[206][x] = 'wall';
    }
  }
  for (let y = 174; y <= 206; y++) {
    if (Math.abs(y - 190) > 2) {
      tiles[y][174] = 'wall';
      tiles[y][206] = 'wall';
    }
  }
  // Freshwater Ruins Cistern Springs (North Watchfire & Citadel Gate)
  for (let y = 38; y <= 41; y++) {
    for (let x = 175; x <= 178; x++) tiles[y][x] = 'water';
  }
  for (let y = 181; y <= 184; y++) {
    for (let x = 156; x <= 159; x++) tiles[y][x] = 'water';
  }
  carveSecretEnclosure(tiles, 318, 64, 'ruins_floor', 'S');
  addBorderWalls(tiles);

  const z = createZoneBuilder('ruins', tiles, biomes, rand);

  z.addPortal({
    id: 'portal_ruins_iron',
    fromZone: 'ruins',
    toZone: 'ironcrag',
    label: 'Ironcrag Foothills',
    x: 190,
    y: 9,
    targetX: 190,
    targetY: 365,
    direction: 'N',
  });
  z.addPortal({
    id: 'portal_ruins_coast',
    fromZone: 'ruins',
    toZone: 'coast',
    label: 'Sunlit Coast',
    x: 9,
    y: 190,
    targetX: 365,
    targetY: 190,
    direction: 'W',
  });

  // Haunted Ruins Structures, Pale Crown Catacombs Dungeon & Secret Reliquary
  z.addBuilding({
    id: 'bldg_ruins_scriptorium',
    name: "Scholar's Sealed Scriptorium",
    subtitle: 'Ruined Archive',
    kind: 'watchtower',
    interiorId: 'interior_ruins_scriptorium',
    zoneId: 'ruins',
    overworldX: 92,
    overworldY: 280,
    doorX: 92,
    doorY: 282,
    interiorMap: createDungeonInteriorMap('ruins', 'watchtower'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [132, 128, 158],
  });
  z.addBuilding({
    id: 'bldg_ruins_catacombs',
    name: 'Catacombs of the Pale Crown',
    subtitle: 'Tier IV Crypt Dungeon',
    kind: 'dungeon_crypt',
    interiorId: 'interior_ruins_catacombs',
    zoneId: 'ruins',
    overworldX: 264,
    overworldY: 112,
    doorX: 264,
    doorY: 114,
    interiorMap: createDungeonInteriorMap('ruins', 'crypt'),
    spawnX: 10,
    spawnY: 18.2,
    exitDoorX: 10,
    exitDoorY: 20,
    ambientRgb: [112, 108, 142],
    isDungeon: true,
  });
  z.addBuilding({
    id: 'bldg_ruins_secret',
    name: 'Pale Crown Reliquary',
    subtitle: 'Secret Ossuary Vault',
    kind: 'secret_sanctum',
    interiorId: 'interior_ruins_secret',
    zoneId: 'ruins',
    overworldX: 318,
    overworldY: 62,
    doorX: 318,
    doorY: 64,
    interiorMap: createDungeonInteriorMap('ruins', 'sanctum'),
    spawnX: 7,
    spawnY: 12.2,
    exitDoorX: 7,
    exitDoorY: 14,
    ambientRgb: [148, 128, 178],
    isSecret: true,
    discovered: false,
  });

  z.nodes.push(
    {
      id: 'chest_ruins_scriptorium',
      kind: 'treasure_chest',
      name: 'Archmage Archive Coffer',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
      interiorId: 'interior_ruins_scriptorium',
      lockDifficulty: 2,
      unlocked: false,
    },
    {
      id: 'herb_ruins_scriptorium',
      kind: 'herb_patch',
      name: 'Preserved Moonleaf Tray',
      x: 11,
      y: 6,
      hp: 15,
      maxHp: 15,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: false,
      interiorId: 'interior_ruins_scriptorium',
    },
    {
      id: 'ore_catacombs_obsidian',
      kind: 'ore_obsidian',
      name: 'Tomb Obsidian Spire',
      x: 4,
      y: 10,
      hp: 85,
      maxHp: 85,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
      interiorId: 'interior_ruins_catacombs',
    },
    {
      id: 'ore_catacombs_mithril',
      kind: 'ore_mithril',
      name: 'Crypt Mithril Seam',
      x: 16,
      y: 10,
      hp: 70,
      maxHp: 70,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
      interiorId: 'interior_ruins_catacombs',
    },
    {
      id: 'chest_catacombs_boss',
      kind: 'treasure_chest',
      name: 'Pale Crown Sarcophagus',
      x: 10,
      y: 2,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
      interiorId: 'interior_ruins_catacombs',
      lockDifficulty: 3,
      unlocked: false,
    },
    {
      id: 'ore_ruins_secret',
      kind: 'ore_obsidian',
      name: 'Reliquary Obsidian Vein',
      x: 11,
      y: 6,
      hp: 85,
      maxHp: 85,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
      interiorId: 'interior_ruins_secret',
    },
    {
      id: 'chest_ruins_secret',
      kind: 'treasure_chest',
      name: 'Sunken Ossuary Cache',
      x: 7,
      y: 3,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
      interiorId: 'interior_ruins_secret',
      lockDifficulty: 3,
      unlocked: false,
    }
  );
  for (let sy = 56; sy <= 72; sy++) {
    for (let sx = 310; sx <= 326; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 110; sy <= 118; sy++) {
    for (let sx = 260; sx <= 268; sx++) z.markOcc(sx, sy);
  }
  for (let sy = 278; sy <= 286; sy++) {
    for (let sx = 88; sx <= 96; sx++) z.markOcc(sx, sy);
  }

  z.nodes.push(
    {
      id: 'waystone_ruins',
      kind: 'waystone',
      name: 'Citadel Gate Waystone',
      x: 164,
      y: 184,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
    },
    {
      id: 'waystone_ruins_north',
      kind: 'waystone',
      name: 'Ruins North Waystone',
      x: 184,
      y: 36,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
    },
    {
      id: 'node_anvil_ruins',
      kind: 'anvil_forge',
      name: 'Watchfire Field Anvil',
      x: 195,
      y: 36,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
    },
    {
      id: 'lantern_ruins_north',
      kind: 'lantern',
      name: 'Iron Brazier',
      x: 192,
      y: 39,
      hp: 999,
      maxHp: 999,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
    }
  );
  z.markOcc(164, 184);
  z.markOcc(184, 36);
  z.markOcc(195, 36);
  z.markOcc(192, 39);

  const ruinsChests: [string, string, number, number][] = [
    ['chest_ruins_side', 'Crypt Reliquary', 92, 286],
    ['chest_ruins_far', 'Barrow Coffer', 318, 294],
    ['chest_citadel', 'Lich Lord Treasury', 198, 180],
  ];
  for (const [id, name, x, y] of ruinsChests) {
    z.nodes.push({
      id,
      kind: 'treasure_chest',
      name,
      x,
      y,
      hp: 1,
      maxHp: 1,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  z.npcs.push(
    {
      id: 'npc_healer_wandering_2',
      name: 'Wandering Healer Soren',
      role: 'Healer',
      x: 170,
      y: 102,
      homeX: 170,
      homeY: 102,
      patrolRadius: 6,
      facing: 'W',
      shirtColor: '#cbd5e1',
      hairColor: '#6b4226',
      skinColor: '#c68c63',
      zoneId: 'ruins',
    },
    {
      id: 'npc_vesper_ruins',
      name: 'Relic Peddler Vesper',
      role: 'Merchant',
      x: 194,
      y: 41,
      homeX: 194,
      homeY: 41,
      patrolRadius: 1.4,
      facing: 'W',
      shirtColor: '#3e2d5c',
      hairColor: '#cbd5e1',
      skinColor: '#dfb08c',
      opensMarket: 'alchemist',
      zoneId: 'ruins',
    },
    {
      id: 'npc_veyra_ruins',
      name: 'Scholar Veyra',
      role: 'Scholar',
      x: 6.5,
      y: 6.5,
      homeX: 6.5,
      homeY: 6.5,
      patrolRadius: 1.2,
      facing: 'S',
      shirtColor: '#2e264d',
      hairColor: '#d1d5db',
      skinColor: '#e9c8b3',
      opensMarket: 'alchemist',
      interiorId: 'interior_ruins_scriptorium',
      zoneId: 'ruins',
    }
  );
  z.markOcc(194, 41);

  z.landmarks.push(
    { id: 'lm_citadel', name: "Malakor's Haunted Citadel", x: 190, y: 190, radius: 18, biome: 'ruins', discovered: false },
    { id: 'lm_barrows', name: "Scholar's Sealed Scriptorium", x: 92, y: 282, radius: 15, biome: 'ruins', discovered: false },
    { id: 'lm_pale_catacombs', name: 'Catacombs of the Pale Crown', x: 264, y: 112, radius: 15, biome: 'ruins', discovered: false },
    { id: 'lm_secret_ossuary', name: 'Sunken Ossuary Vault', x: 318, y: 64, radius: 9, biome: 'ruins', discovered: false, isSecret: true, interiorId: 'interior_ruins_secret' }
  );

  let count = 1;
  for (let i = 0; i < 2800; i++) {
    const x = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    const y = Math.floor(rand() * (MAP_SIZE - 10)) + 5;
    if (x >= 170 && x <= 210 && y >= 170 && y <= 210) continue;
    if (!z.isClear(x, y)) continue;
    const isObsidian = rand() < 0.65;
    z.nodes.push({
      id: `node_ru_${count++}`,
      kind: isObsidian ? 'ore_obsidian' : 'ore_mithril',
      name: isObsidian ? 'Obsidian Spire' : 'Mithril Vein',
      x,
      y,
      hp: isObsidian ? 85 : 70,
      maxHp: isObsidian ? 85 : 70,
      respawnTimer: 0,
      biome: 'ruins',
      blocksMovement: true,
    });
    z.markOcc(x, y);
  }

  // Risen Knights patrolling outer ruins & inner citadel
  const skelCoords: [number, number][] = [
    [178, 180], [200, 182], [180, 198], [198, 198],
    [138, 146], [242, 138], [134, 246], [248, 252],
    [94, 278], [298, 286], [268, 86], [88, 92], [188, 304], [312, 178],
  ];
  skelCoords.forEach(([ax, ay]) => {
    z.spawnEnemy(
      'skeleton',
      'Risen Knight',
      ax,
      ay,
      100,
      17,
      2.2,
      ['steel_ingot', 'healing_potion', 'obsidian_shard'],
      [24, 46]
    );
    z.spawnEnemy(
      'skeleton',
      'Risen Knight',
      ax + 4,
      ay + 2,
      100,
      17,
      2.2,
      ['steel_ingot', 'healing_potion', 'obsidian_shard'],
      [24, 46]
    );
  });

  // Malakor the Lich Lord inside Haunted Citadel
  z.spawnEnemy(
    'lich_lord',
    'Malakor the Lich Lord',
    190,
    190,
    320,
    28,
    1.85,
    ['mithril_ingot', 'obsidian_shard', 'tax_ledger', 'mana_potion'],
    [130, 210],
    true
  );

  // Hostile Wraith-Hounds prowling the Haunted Ruins
  const wraithCoords: [number, number][] = [
    [152, 168], [228, 164], [146, 224], [234, 228], [116, 118], [282, 118], [114, 268], [284, 268], [190, 84],
  ];
  for (const [wx, wy] of wraithCoords) {
    z.spawnEnemy(
      'gloom_stalker',
      'Wraith-Hound',
      wx,
      wy,
      92,
      16,
      2.9,
      ['obsidian_shard', 'mana_potion', 'cured_hide'],
      [18, 36]
    );
  }

  // Neutral Prism-Tail Vulpines & Friendly Sanctuary Wisps in Haunted Ruins
  const ruinsFoxes: [number, number][] = [[64, 178], [178, 56], [312, 128], [148, 318]];
  for (const [fx, fy] of ruinsFoxes) {
    z.spawnEnemy('crystal_fox', 'Prism-Tail Vulpine', fx, fy, 86, 14, 2.65, ['mithril_ore', 'mana_potion', 'arcane_herb'], [16, 30], false, {
      disposition: 'neutral',
      wanderRadius: 5,
    });
  }
  const ruinsWisps: [number, number][] = [[166, 182], [186, 42], [192, 124], [82, 192]];
  for (const [wx, wy] of ruinsWisps) {
    z.spawnEnemy('lantern_wisp', 'Sanctuary Wisp', wx, wy, 40, 6, 1.4, ['arcane_herb', 'mana_potion'], [2, 6], false, {
      disposition: 'friendly',
      wanderRadius: 4.5,
    });
  }

  // Catacombs of the Pale Crown Dungeon Interior Enemies & Sub-Boss + Secret Reliquary Guard
  z.spawnEnemy('skeleton', 'Catacomb Guard', 4, 10, 108, 18, 2.25, ['steel_ingot', 'ectoplasm', 'healing_potion'], [24, 46], false, {
    interiorId: 'interior_ruins_catacombs',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('gloom_stalker', 'Crypt Wraith-Hound', 16, 10, 98, 17, 2.85, ['ectoplasm', 'obsidian_shard', 'mana_potion'], [24, 44], false, {
    interiorId: 'interior_ruins_catacombs',
    wanderRadius: 2.2,
  });
  z.spawnEnemy('skeleton', 'Tomb Sentinel', 10, 10, 114, 18, 2.25, ['mithril_ore', 'ectoplasm', 'treasure_map'], [26, 48], false, {
    interiorId: 'interior_ruins_catacombs',
    wanderRadius: 2.5,
  });
  z.spawnEnemy('lich_lord', 'Pale Crown Warden', 10, 4, 275, 25, 1.9, ['mithril_ingot', 'ectoplasm', 'obsidian_shard', 'treasure_map', 'soul_seal'], [100, 165], true, {
    interiorId: 'interior_ruins_catacombs',
    wanderRadius: 2.0,
  });
  z.spawnEnemy('skeleton', 'Ossuary Guardian', 7, 7, 112, 18, 2.2, ['ectoplasm', 'obsidian_shard', 'treasure_map'], [28, 52], false, {
    interiorId: 'interior_ruins_secret',
    wanderRadius: 2.2,
  });

  // Named Elite Quarry of Haunted Ruins
  z.spawnEnemy(
    'skeleton',
    'Lord Marshal Vaelor',
    188,
    258,
    265,
    24,
    2.3,
    ['ruins_astral_nectar', 'mithril_ingot', 'ectoplasm', 'soul_seal'],
    [72, 120],
    false,
    {
      wanderRadius: 4.5,
      isElite: true,
      eliteId: 'elite_vaelor_knight',
      eliteTitle: 'Undying Champion of the Pale Crown',
    }
  );

  return z.build();
}

export function generateWorld(): {
  zones: Record<BiomeId, ZoneData>;
} {
  const rand = seededRand(84091);
  return {
    zones: {
      valenford: generateValenfordZone(rand),
      woods: generateWoodsZone(rand),
      ironcrag: generateIroncragZone(rand),
      coast: generateCoastZone(rand),
      caldera: generateCalderaZone(rand),
      ruins: generateRuinsZone(rand),
    },
  };
}
