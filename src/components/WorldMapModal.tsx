import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Compass, MapPin, Navigation, Sparkles, Users, X } from 'lucide-react';
import { BiomeId, PlayerCorpse, PlayerState, QuestProgress, TileType, ZoneData } from '../game/types';
import { BIOME_META, BIOME_ORDER } from '../game/worldGen';

interface WorldMapModalProps {
  zones: Record<BiomeId, ZoneData>;
  activeZoneId: BiomeId;
  player: PlayerState;
  quests?: QuestProgress[];
  corpses: PlayerCorpse[];
  exploredByZone: Record<BiomeId, boolean[][]>;
  overworldPos?: { x: number; y: number };
  onFastTravelWaystone?: (zoneId: BiomeId, waystoneId: string) => void;
  onSetCustomWaypoint?: (wp: { zoneId: BiomeId; x: number; y: number; label?: string } | null) => void;
  autoMarchActive?: boolean;
  onToggleAutoMarch?: () => void;
  onClose: () => void;
}

const TILE_RGB: Record<TileType, [number, number, number]> = {
  grass: [61, 94, 55],
  forest_floor: [38, 64, 38],
  dirt: [122, 90, 61],
  cobble: [99, 104, 115],
  forge_floor: [122, 69, 54],
  stone: [85, 89, 97],
  ruins_floor: [50, 55, 66],
  water: [43, 93, 130],
  sand: [184, 154, 100],
  bridge: [141, 91, 52],
  wood_floor: [89, 60, 38],
  carpet: [117, 41, 46],
  wall: [31, 34, 41],
};

function getSectorDirection(x: number, y: number, size: number): string {
  const third = size / 3;
  const ns = y < third ? 'North' : y > third * 2 ? 'South' : '';
  const ew = x < third ? 'West' : x > third * 2 ? 'East' : '';
  if (!ns && !ew) return 'Central';
  return `${ns}${ew ? (ns ? '-' : '') + ew : ''}`;
}

export const WorldMapModal = React.memo(function WorldMapModal({
  zones,
  activeZoneId,
  player,
  quests = [],
  corpses,
  exploredByZone,
  overworldPos,
  onFastTravelWaystone,
  onSetCustomWaypoint,
  autoMarchActive = false,
  onToggleAutoMarch,
  onClose,
}: WorldMapModalProps) {
  const [selectedZoneId, setSelectedZoneId] = useState<BiomeId>(activeZoneId);
  const [dirTab, setDirTab] = useState<'waystones' | 'people' | 'sites'>('waystones');
  const zone = zones[selectedZoneId];
  const map = zone.map;
  const explored = exploredByZone[selectedZoneId];
  const mapX = overworldPos ? overworldPos.x : player.x;
  const mapY = overworldPos ? overworldPos.y : player.y;
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  const attunedSet = useMemo(
    () => new Set(player.attunedWaystones ?? ['waystone_valenford_west']),
    [player.attunedWaystones]
  );

  const waystoneChargeCount = useMemo(
    () =>
      player.inventory
        .filter((it) => it.templateId === 'waystone_charge')
        .reduce((acc, it) => acc + (it.quantity ?? 1), 0),
    [player.inventory]
  );

  const zoneWaystones = useMemo(
    () => zone.nodes.filter((n) => n.kind === 'waystone' && !n.interiorId),
    [zone.nodes]
  );

  const allAttunedWaystones = useMemo(() => {
    const list: { zoneId: BiomeId; id: string; name: string; x: number; y: number }[] = [];
    for (const zid of BIOME_ORDER) {
      const z = zones[zid];
      if (!z) continue;
      for (const node of z.nodes) {
        if (node.kind === 'waystone' && !node.interiorId && attunedSet.has(node.id)) {
          list.push({ zoneId: zid, id: node.id, name: node.name, x: node.x, y: node.y });
        }
      }
    }
    return list;
  }, [zones, attunedSet]);

  const exploredPct = useMemo(() => {
    let exploredCount = 0;
    for (let y = 0; y < map.height; y++) {
      const row = explored?.[y];
      if (!row) continue;
      for (let x = 0; x < map.width; x++) {
        if (row[x]) exploredCount++;
      }
    }
    return Math.round((exploredCount / (map.width * map.height)) * 100);
  }, [map, explored]);

  const discoveredLandmarks = useMemo(
    () => zone.landmarks.filter((l) => l.discovered).length,
    [zone.landmarks]
  );
  const visibleLandmarks = useMemo(
    () => zone.landmarks.filter((l) => !l.isSecret || l.discovered),
    [zone.landmarks]
  );
  const zoneClues = useMemo(
    () => (player.treasureClues ?? []).filter((c) => c.zoneId === selectedZoneId),
    [player.treasureClues, selectedZoneId]
  );
  const zoneCorpses = useMemo(
    () => corpses.filter((c) => (c.zoneId ?? 'valenford') === selectedZoneId),
    [corpses, selectedZoneId]
  );

  // Bake 380x380 explored terrain ImageData only when map/explored/selectedZone changes
  const terrainCanvas = useMemo(() => {
    if (typeof document === 'undefined') return null;
    const off = document.createElement('canvas');
    off.width = map.width;
    off.height = map.height;
    const octx = off.getContext('2d');
    if (!octx) return null;

    const img = octx.createImageData(map.width, map.height);
    const data = img.data;
    for (let y = 0; y < map.height; y++) {
      const exploredRow = explored?.[y];
      const tileRow = map.tiles[y];
      for (let x = 0; x < map.width; x++) {
        const idx = (y * map.width + x) * 4;
        if (!exploredRow?.[x]) {
          data[idx] = 18;
          data[idx + 1] = 21;
          data[idx + 2] = 28;
          data[idx + 3] = 255;
        } else {
          const rgb = TILE_RGB[tileRow[x]] || TILE_RGB.grass;
          data[idx] = rgb[0];
          data[idx + 1] = rgb[1];
          data[idx + 2] = rgb[2];
          data[idx + 3] = 255;
        }
      }
    }
    octx.putImageData(img, 0, 0);
    return off;
  }, [map, explored, selectedZoneId]);

  const activeQuestByNpc = (questId?: string): QuestProgress | undefined =>
    questId ? quests.find((q) => q.id === questId && q.stage < 99) : undefined;

  const handleCanvasClick = (e: React.MouseEvent<HTMLCanvasElement>) => {
    if (!onSetCustomWaypoint || !canvasRef.current) return;
    const rect = canvasRef.current.getBoundingClientRect();
    if (rect.width <= 0 || rect.height <= 0) return;

    // Account for object-contain letterbox inside canvas element
    const canvasAspect = map.width / map.height;
    const elemAspect = rect.width / rect.height;
    let renderW = rect.width;
    let renderH = rect.height;
    let offsetX = 0;
    let offsetY = 0;
    if (elemAspect > canvasAspect) {
      renderW = rect.height * canvasAspect;
      offsetX = (rect.width - renderW) / 2;
    } else {
      renderH = rect.width / canvasAspect;
      offsetY = (rect.height - renderH) / 2;
    }

    const relX = e.clientX - rect.left - offsetX;
    const relY = e.clientY - rect.top - offsetY;
    if (relX < 0 || relY < 0 || relX > renderW || relY > renderH) return;

    const tileX = Math.max(2, Math.min(map.width - 3, Math.round((relX / renderW) * map.width)));
    const tileY = Math.max(2, Math.min(map.height - 3, Math.round((relY / renderH) * map.height)));
    onSetCustomWaypoint({
      zoneId: selectedZoneId,
      x: tileX,
      y: tileY,
      label: `${BIOME_META[selectedZoneId].shortName} (${tileX}, ${tileY})`,
    });
  };

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const scale = 2;
    ctx.imageSmoothingEnabled = false;
    ctx.fillStyle = '#0d0f14';
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    if (terrainCanvas) {
      ctx.drawImage(terrainCanvas, 0, 0, canvas.width, canvas.height);
    }

    // Connecting Biome Paths / Portals (only for current or explored realms)
    if (selectedZoneId === activeZoneId || exploredPct > 0) {
      for (const portal of zone.portals) {
        const px = portal.x * scale;
        const py = portal.y * scale;
        ctx.fillStyle = '#38bdf8';
        ctx.beginPath();
        ctx.arc(px, py, 8, 0, Math.PI * 2);
        ctx.fill();
        ctx.strokeStyle = '#ffffff';
        ctx.lineWidth = 2;
        ctx.stroke();

        ctx.font = '700 18px "Plus Jakarta Sans", sans-serif';
        ctx.textAlign =
          portal.direction === 'E' ? 'right' : portal.direction === 'W' ? 'left' : 'center';
        const labelX =
          portal.direction === 'E' ? px - 14 : portal.direction === 'W' ? px + 14 : px;
        const labelY =
          portal.direction === 'N' ? py + 24 : portal.direction === 'S' ? py - 14 : py + 6;
        ctx.fillStyle = '#0d0f14';
        ctx.fillText(`→ ${portal.label}`, labelX + 2, labelY + 2);
        ctx.fillStyle = '#bae6fd';
        ctx.fillText(`→ ${portal.label}`, labelX, labelY);
      }
    }

    // Explored or Attuned Waystones (violet/cyan diamonds)
    for (const node of zone.nodes) {
      if (node.kind !== 'waystone' || node.interiorId) continue;
      const isAttuned = attunedSet.has(node.id);
      if (!isAttuned && !explored?.[Math.floor(node.y)]?.[Math.floor(node.x)]) continue;
      const wx = node.x * scale;
      const wy = node.y * scale;
      ctx.fillStyle = isAttuned ? '#38bdf8' : '#a78bfa';
      ctx.beginPath();
      ctx.moveTo(wx, wy - 8);
      ctx.lineTo(wx + 7, wy);
      ctx.lineTo(wx, wy + 8);
      ctx.lineTo(wx - 7, wy);
      ctx.closePath();
      ctx.fill();
      ctx.strokeStyle = isAttuned ? '#fef08a' : '#ffffff';
      ctx.lineWidth = 1.8;
      ctx.stroke();
    }

    // Buildings & Indoor NPC Quest Pins
    for (const b of zone.buildings) {
      if (b.isSecret && !b.discovered) continue;
      const bx = Math.round(b.overworldX);
      const by = Math.round(b.overworldY);
      const isTownVisible = selectedZoneId === 'valenford' || !!explored?.[by]?.[bx] || !!b.discovered;
      if (!isTownVisible) continue;
      const px = b.overworldX * scale;
      const py = b.overworldY * scale;
      if (b.kind === 'dungeon_crypt' || b.kind === 'cave_grotto') {
        ctx.fillStyle = b.kind === 'dungeon_crypt' ? '#e11d48' : '#a855f7';
        ctx.strokeStyle = '#f5d0fe';
      } else if (b.kind === 'secret_sanctum') {
        ctx.fillStyle = '#38bdf8';
        ctx.strokeStyle = '#e0f2fe';
      } else if (b.kind === 'watchtower') {
        ctx.fillStyle = '#f59e0b';
        ctx.strokeStyle = '#fef3c7';
      } else {
        ctx.fillStyle = '#d97706';
        ctx.strokeStyle = '#fef3c7';
      }
      ctx.fillRect(px - 6, py - 6, 12, 12);
      ctx.lineWidth = 1.8;
      ctx.strokeRect(px - 6, py - 6, 12, 12);

      const indoorNpcs = zone.npcs.filter((n) => !n.dead && n.interiorId === b.interiorId);
      const hasIndoorQuest = indoorNpcs.some((n) => {
        const q = activeQuestByNpc(n.questId);
        return !!q && (q.stage > 0 || (player.metNpcs ?? []).includes(n.id));
      });
      if (hasIndoorQuest) {
        ctx.fillStyle = '#fbbf24';
        ctx.font = '800 18px "Cinzel", serif';
        ctx.textAlign = 'center';
        ctx.fillText('!', px, py - 9);
      }
    }

    // Discovered landmarks
    for (const lm of zone.landmarks) {
      if (!lm.discovered) continue;
      ctx.fillStyle = lm.isSecret ? '#38bdf8' : '#c89b3c';
      ctx.fillRect(lm.x * scale - 5, lm.y * scale - 5, 10, 10);
      ctx.strokeStyle = '#111317';
      ctx.lineWidth = 1.5;
      ctx.strokeRect(lm.x * scale - 5, lm.y * scale - 5, 10, 10);
    }

    // Charted Treasure Map clues (Golden X)
    for (const clue of zoneClues) {
      const tx = clue.x * scale;
      const ty = clue.y * scale;
      ctx.save();
      ctx.strokeStyle = '#111317';
      ctx.lineWidth = 5;
      ctx.beginPath();
      ctx.moveTo(tx - 6, ty - 6);
      ctx.lineTo(tx + 6, ty + 6);
      ctx.moveTo(tx + 6, ty - 6);
      ctx.lineTo(tx - 6, ty + 6);
      ctx.stroke();

      ctx.strokeStyle = '#fbbf24';
      ctx.lineWidth = 2.6;
      ctx.beginPath();
      ctx.moveTo(tx - 6, ty - 6);
      ctx.lineTo(tx + 6, ty + 6);
      ctx.moveTo(tx + 6, ty - 6);
      ctx.lineTo(tx - 6, ty + 6);
      ctx.stroke();
      ctx.restore();
    }

    // Explored or met living outdoor NPCs
    for (const npc of zone.npcs) {
      if (npc.dead || npc.interiorId) continue;
      const isMet = (player.metNpcs ?? []).includes(npc.id);
      const isVisible =
        isMet ||
        selectedZoneId === 'valenford' ||
        !!explored?.[Math.floor(npc.y)]?.[Math.floor(npc.x)];
      if (!isVisible) continue;
      const nx = npc.x * scale;
      const ny = npc.y * scale;
      ctx.fillStyle = npc.role === 'Healer' ? '#34d399' : '#38bdf8';
      ctx.fillRect(nx - 4, ny - 4, 9, 9);
      ctx.strokeStyle = '#0d0f14';
      ctx.lineWidth = 1.5;
      ctx.strokeRect(nx - 4, ny - 4, 9, 9);

      const npcQuest = activeQuestByNpc(npc.questId);
      if (npcQuest && (npcQuest.stage > 0 || isMet)) {
        ctx.fillStyle = '#fbbf24';
        ctx.font = '800 18px "Cinzel", serif';
        ctx.textAlign = 'center';
        ctx.fillText('!', nx, ny - 8);
      }
    }

    // Player Corpses in selected zone (map indoor corpses onto their host building)
    for (const corpse of zoneCorpses) {
      let cx = corpse.x;
      let cy = corpse.y;
      if (corpse.interiorId) {
        const host = zone.buildings.find((b) => b.interiorId === corpse.interiorId);
        if (host) {
          cx = host.overworldX;
          cy = host.overworldY;
        }
      }
      ctx.fillStyle = '#ef4444';
      ctx.fillRect(Math.round(cx * scale) - 5, Math.round(cy * scale) - 5, 11, 11);
      ctx.strokeStyle = '#ffffff';
      ctx.lineWidth = 2;
      ctx.strokeRect(Math.round(cx * scale) - 5, Math.round(cy * scale) - 5, 11, 11);
    }

    // Custom Waypoint Pin (B3)
    const wp = player.customWaypoint;
    if (wp && wp.zoneId === selectedZoneId) {
      const wx = Math.round(wp.x * scale);
      const wy = Math.round(wp.y * scale);
      // Dashed guide line if in active zone
      if (selectedZoneId === activeZoneId) {
        ctx.save();
        ctx.strokeStyle = 'rgba(34, 211, 238, 0.7)';
        ctx.lineWidth = 2;
        ctx.setLineDash([6, 4]);
        ctx.beginPath();
        ctx.moveTo(Math.round(mapX * scale), Math.round(mapY * scale));
        ctx.lineTo(wx, wy);
        ctx.stroke();
        ctx.restore();
      }
      ctx.save();
      ctx.strokeStyle = '#22d3ee';
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.arc(wx, wy, 11, 0, Math.PI * 2);
      ctx.stroke();

      ctx.fillStyle = '#06b6d4';
      ctx.beginPath();
      ctx.moveTo(wx, wy - 7);
      ctx.lineTo(wx + 6, wy);
      ctx.lineTo(wx, wy + 7);
      ctx.lineTo(wx - 6, wy);
      ctx.closePath();
      ctx.fill();
      ctx.strokeStyle = '#ffffff';
      ctx.lineWidth = 1.6;
      ctx.stroke();
      ctx.restore();
    }

    // Player marker if viewing active zone
    if (selectedZoneId === activeZoneId) {
      ctx.fillStyle = '#f59e0b';
      ctx.fillRect(Math.round(mapX * scale) - 5, Math.round(mapY * scale) - 5, 11, 11);
      ctx.strokeStyle = '#ffffff';
      ctx.lineWidth = 2;
      ctx.strokeRect(Math.round(mapX * scale) - 5, Math.round(mapY * scale) - 5, 11, 11);
    }
  }, [
    zone,
    map,
    terrainCanvas,
    mapX,
    mapY,
    explored,
    exploredPct,
    selectedZoneId,
    activeZoneId,
    zoneCorpses,
    quests,
    zoneClues,
    player.metNpcs,
    player.customWaypoint,
    attunedSet,
  ]);

  const metNpcSet = useMemo(() => new Set(player.metNpcs ?? []), [player.metNpcs]);
  const livingNpcs = useMemo(
    () =>
      zone.npcs.filter((n) => {
        if (n.dead) return false;
        const isMet = metNpcSet.has(n.id);
        if (n.interiorId) {
          const host = zone.buildings.find((b) => b.interiorId === n.interiorId);
          if (host?.isSecret && !host.discovered) return false;
          return isMet || !!host?.discovered;
        }
        return isMet || !!explored?.[Math.floor(n.y)]?.[Math.floor(n.x)];
      }),
    [zone.npcs, zone.buildings, metNpcSet, explored]
  );

  const customWp = player.customWaypoint;

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg shadow-2xl p-4 sm:p-5 max-w-3xl w-full max-h-[92dvh] flex flex-col">
        <div className="flex items-center justify-between mb-2.5 shrink-0">
          <div>
            <h2 className="text-base sm:text-lg font-bold text-[#f5e6c4]">
              Atlas · {BIOME_META[selectedZoneId].name}
            </h2>
            <p className="text-xs text-[#8f96a3] font-mono-num">
              {BIOME_META[selectedZoneId].danger} · Charted: {exploredPct}% · Sites: {discoveredLandmarks}/{visibleLandmarks.length}
              {selectedZoneId === activeZoneId ? ` · Pos (${Math.floor(mapX)}, ${Math.floor(mapY)})` : ''}
            </p>
          </div>
          <div className="flex items-center gap-2">
            <span className="px-2.5 py-1 rounded bg-[#1e1a2e] border border-[#7c3aed]/50 text-[#c4b5fd] text-xs font-mono-num flex items-center gap-1.5">
              <Sparkles className="w-3.5 h-3.5 text-[#a78bfa]" />
              <span>Aether-Charges: {waystoneChargeCount}</span>
            </span>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close map"
              className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-md hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Region Map Switcher */}
        <div className="flex gap-1.5 overflow-x-auto pb-2 mb-2 shrink-0">
          {BIOME_ORDER.map((id) => {
            const meta = BIOME_META[id];
            const isSel = id === selectedZoneId;
            const isHere = id === activeZoneId;
            const hasCorpse = corpses.some((c) => (c.zoneId ?? 'valenford') === id);
            return (
              <button
                key={id}
                type="button"
                onClick={() => setSelectedZoneId(id)}
                className={`min-h-[40px] px-2.5 py-1 rounded text-xs font-medium whitespace-nowrap border flex items-center gap-1.5 transition-colors ${
                  isSel
                    ? 'bg-[#262c39] border-[#c89b3c] text-[#f5e6c4]'
                    : 'bg-[#111317] border-[#2a2f3b] text-[#a6acb8] hover:text-white'
                }`}
              >
                {isHere && <span className="w-2 h-2 rounded-full bg-[#f59e0b] shrink-0" />}
                {hasCorpse && <span className="w-2 h-2 rounded-full bg-[#ef4444] shrink-0" />}
                <span>{meta.shortName}</span>
              </button>
            );
          })}
        </div>

        <canvas
          ref={canvasRef}
          width={map.width * 2}
          height={map.height * 2}
          onClick={handleCanvasClick}
          title="Click anywhere on the map to pin a custom travel waypoint"
          className="pixelated w-full max-h-[36dvh] object-contain rounded border border-[#272c38] bg-[#0d0f14] shrink-0 cursor-crosshair"
        />

        {/* Waypoint & Auto-March Bar (B3) */}
        <div className="mt-2 px-2.5 py-1.5 rounded bg-[#111317] border border-[#252a34] flex flex-wrap items-center justify-between gap-2 text-xs shrink-0">
          <div className="flex items-center gap-2 text-[#a6acb8]">
            <Navigation className="w-3.5 h-3.5 text-[#22d3ee] shrink-0" />
            {customWp ? (
              <span>
                Pinned Waypoint:{' '}
                <strong className="text-[#67e8f9]">
                  {BIOME_META[customWp.zoneId].shortName} ({customWp.x}, {customWp.y})
                </strong>
                {customWp.zoneId === activeZoneId && (
                  <span className="text-[#8f96a3] ml-1.5 font-mono-num">
                    · {Math.round(Math.hypot(customWp.x - mapX, customWp.y - mapY))}m away
                  </span>
                )}
              </span>
            ) : (
              <span>Click anywhere on the Atlas canvas above to place a custom navigation pin.</span>
            )}
          </div>
          {customWp && (
            <div className="flex items-center gap-1.5">
              {customWp.zoneId === activeZoneId && onToggleAutoMarch && (
                <button
                  type="button"
                  onClick={() => {
                    onToggleAutoMarch();
                    onClose();
                  }}
                  className={`px-2.5 py-1 rounded text-[11px] font-semibold border transition-colors ${
                    autoMarchActive
                      ? 'bg-[#0891b2] border-[#67e8f9] text-white'
                      : 'bg-[#162733] border-[#22d3ee]/50 text-[#67e8f9] hover:bg-[#1e3747]'
                  }`}
                >
                  {autoMarchActive ? 'Auto-Marching [N]' : 'Auto-March to Pin [N]'}
                </button>
              )}
              {onSetCustomWaypoint && (
                <button
                  type="button"
                  onClick={() => onSetCustomWaypoint(null)}
                  className="px-2 py-1 rounded text-[11px] bg-[#1e222b] border border-[#323846] text-[#a6acb8] hover:text-white"
                >
                  Clear Pin
                </button>
              )}
            </div>
          )}
        </div>

        <div className="mt-2 flex flex-wrap items-center justify-between gap-2 shrink-0">
          <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-[11px] text-[#a6acb8]">
            <span className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 bg-[#f59e0b] border border-white inline-block" /> You
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rotate-45 bg-[#38bdf8] border border-[#fef08a] inline-block" /> Attuned Waystone
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 rotate-45 bg-[#06b6d4] border border-white inline-block" /> Pin
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 bg-[#d97706] border border-[#fef3c7] inline-block" /> Structure
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 bg-[#a855f7] border border-[#f5d0fe] inline-block" /> Dungeon
            </span>
            <span className="flex items-center gap-1.5">
              <span className="text-[#fbbf24] font-bold leading-none">X</span> Treasure
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2.5 h-2.5 bg-[#ef4444] border border-white inline-block" /> Corpse
            </span>
          </div>

          <div className="flex items-center gap-1 bg-[#111317] p-0.5 rounded border border-[#252a34] text-[11px]">
            <button
              type="button"
              onClick={() => setDirTab('waystones')}
              className={`px-2 py-1 rounded flex items-center gap-1 font-medium ${
                dirTab === 'waystones' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#8f96a3] hover:text-white'
              }`}
            >
              <Sparkles className="w-3 h-3" />
              <span>Waystones ({allAttunedWaystones.length})</span>
            </button>
            <button
              type="button"
              onClick={() => setDirTab('people')}
              className={`px-2 py-1 rounded flex items-center gap-1 font-medium ${
                dirTab === 'people' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#8f96a3] hover:text-white'
              }`}
            >
              <Users className="w-3 h-3" />
              <span>People</span>
            </button>
            <button
              type="button"
              onClick={() => setDirTab('sites')}
              className={`px-2 py-1 rounded flex items-center gap-1 font-medium ${
                dirTab === 'sites' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#8f96a3] hover:text-white'
              }`}
            >
              <Compass className="w-3 h-3" />
              <span>Landmarks</span>
            </button>
          </div>
        </div>

        {/* Regional Directory */}
        <div className="mt-2.5 pt-2.5 border-t border-[#252a34] overflow-y-auto flex-1 min-h-[110px]">
          {dirTab === 'waystones' ? (
            <div className="space-y-2 text-xs">
              <div className="flex items-center justify-between text-[11px] text-[#a6acb8] px-1">
                <span>
                  Interact with any Waystone obelisk (`[F]`) in the world to attune it. Fast travel costs{' '}
                  <strong className="text-[#c4b5fd]">1 Waystone Aether-Charge</strong> (craftable in Field Supplies).
                </span>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {zoneWaystones.map((ws) => {
                  const isAttuned = attunedSet.has(ws.id);
                  const isCharted = isAttuned || !!explored?.[Math.floor(ws.y)]?.[Math.floor(ws.x)];
                  return (
                    <div
                      key={ws.id}
                      className={`rounded px-3 py-2 border flex items-center justify-between gap-2 ${
                        isAttuned
                          ? 'bg-[#151824] border-[#6366f1]/50'
                          : 'bg-[#111317] border-[#242a36]'
                      }`}
                    >
                      <div className="min-w-0">
                        <div className="flex items-center gap-1.5">
                          <span className="w-2.5 h-2.5 rotate-45 bg-[#38bdf8] border border-[#fef08a] inline-block shrink-0" />
                          <span className="font-semibold text-[#f5e6c4] truncate">
                            {isCharted ? ws.name : 'Uncharted Waystone'}
                          </span>
                        </div>
                        <div className="text-[11px] text-[#8f96a3] mt-0.5 font-mono-num">
                          {isAttuned
                            ? `Attuned · (${ws.x}, ${ws.y})`
                            : isCharted
                              ? `Unattuned — Inspect [F] at (${ws.x}, ${ws.y})`
                              : `Unattuned · ${getSectorDirection(ws.x, ws.y, map.width)} Sector`}
                        </div>
                      </div>
                      {isAttuned && onFastTravelWaystone ? (
                        <button
                          type="button"
                          disabled={waystoneChargeCount < 1}
                          onClick={() => onFastTravelWaystone(selectedZoneId, ws.id)}
                          className={`px-2.5 py-1.5 rounded text-[11px] font-semibold border shrink-0 transition-colors ${
                            waystoneChargeCount >= 1
                              ? 'bg-[#312e81] hover:bg-[#3730a3] border-[#818cf8] text-[#e0e7ff]'
                              : 'bg-[#1a1d24] border-[#2d323e] text-[#6e7685] cursor-not-allowed'
                          }`}
                        >
                          {waystoneChargeCount >= 1 ? 'Travel (1 Charge)' : 'Need Charge'}
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() =>
                            isCharted &&
                            onSetCustomWaypoint?.({
                              zoneId: selectedZoneId,
                              x: ws.x,
                              y: ws.y,
                              label: ws.name,
                            })
                          }
                          disabled={!isCharted}
                          className="px-2 py-1 rounded text-[11px] bg-[#1a1e28] border border-[#2e3442] text-[#93c5fd] disabled:opacity-40 shrink-0"
                        >
                          {isCharted ? 'Pin' : 'Locked'}
                        </button>
                      )}
                    </div>
                  );
                })}
              </div>
              {allAttunedWaystones.filter((w) => w.zoneId !== selectedZoneId).length > 0 && (
                <div className="pt-1">
                  <div className="text-[11px] font-semibold text-[#a6acb8] mb-1.5 px-1">
                    Attuned Waystones in Other Realms
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                    {allAttunedWaystones
                      .filter((w) => w.zoneId !== selectedZoneId)
                      .map((ws) => (
                        <div
                          key={ws.id}
                          className="bg-[#131620] border border-[#4f46e5]/40 rounded px-3 py-2 flex items-center justify-between gap-2"
                        >
                          <div className="min-w-0">
                            <div className="font-semibold text-[#e0e7ff] truncate">{ws.name}</div>
                            <div className="text-[11px] text-[#8f96a3]">
                              {BIOME_META[ws.zoneId].shortName} · ({ws.x}, {ws.y})
                            </div>
                          </div>
                          {onFastTravelWaystone && (
                            <button
                              type="button"
                              disabled={waystoneChargeCount < 1}
                              onClick={() => onFastTravelWaystone(ws.zoneId, ws.id)}
                              className={`px-2.5 py-1.5 rounded text-[11px] font-semibold border shrink-0 transition-colors ${
                                waystoneChargeCount >= 1
                                  ? 'bg-[#312e81] hover:bg-[#3730a3] border-[#818cf8] text-[#e0e7ff]'
                                  : 'bg-[#1a1d24] border-[#2d323e] text-[#6e7685] cursor-not-allowed'
                              }`}
                            >
                              {waystoneChargeCount >= 1 ? 'Travel (1 Charge)' : 'Need Charge'}
                            </button>
                          )}
                        </div>
                      ))}
                  </div>
                </div>
              )}
            </div>
          ) : dirTab === 'people' ? (
            livingNpcs.length === 0 ? (
              <div className="bg-[#111317] border border-dashed border-[#242a36] rounded px-4 py-5 text-center text-xs text-[#8f96a3]">
                No contacts met or spotted in this region yet. Explore further or speak with locals to chart them here.
              </div>
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs">
                {livingNpcs.map((npc) => {
                  const hostBuilding = npc.interiorId
                    ? zone.buildings.find((b) => b.interiorId === npc.interiorId)
                    : undefined;
                  const q = activeQuestByNpc(npc.questId);
                  const services: string[] = [];
                  if (npc.opensForge) services.push('Forge');
                  if (npc.opensMarket) services.push('Trade');
                  if (npc.role === 'Healer') services.push('Healing');
                  if (q && (q.stage > 0 || metNpcSet.has(npc.id))) {
                    services.push(q.stage === 0 ? 'Quest Available' : 'Active Quest');
                  }
                  const locText = hostBuilding
                    ? `${hostBuilding.name} (${Math.round(hostBuilding.doorX)}, ${Math.round(hostBuilding.doorY)})`
                    : `${getSectorDirection(npc.x, npc.y, map.width)} · (${Math.round(npc.x)}, ${Math.round(npc.y)})`;

                  return (
                    <div
                      key={npc.id}
                      className="bg-[#111317] border border-[#242a36] rounded px-3 py-2 flex items-start justify-between gap-2"
                    >
                      <div className="min-w-0">
                        <div className="flex items-center gap-1.5">
                          <span className="font-semibold text-[#f5e6c4] truncate">{npc.name}</span>
                          {q && (q.stage > 0 || metNpcSet.has(npc.id)) && (
                            <span className="text-[10px] font-bold text-[#fbbf24]">
                              {q.stage === 0 ? '!' : '?'}
                            </span>
                          )}
                        </div>
                        <div className="text-[11px] text-[#8f96a3] truncate">{locText}</div>
                        {services.length > 0 && (
                          <div className="text-[10px] text-[#93c5fd] mt-0.5">
                            {services.join(' · ')}
                          </div>
                        )}
                      </div>
                      <span className="text-[10px] text-[#6e7685] shrink-0">{npc.role}</span>
                    </div>
                  );
                })}
              </div>
            )
          ) : (
            <div className="space-y-2.5 text-xs">
              {zoneClues.length > 0 && (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                  {zoneClues.map((clue) => (
                    <div
                      key={clue.id}
                      className="bg-[#1b1710] border border-[#c89b3c]/60 rounded px-3 py-2 flex items-center justify-between gap-2"
                    >
                      <div className="flex items-center gap-2 min-w-0">
                        <span className="text-[#fbbf24] font-bold text-xs shrink-0">X</span>
                        <span className="text-[#fde68a] font-semibold truncate">
                          {clue.title} (Tier {clue.tier})
                        </span>
                      </div>
                      <span className="text-[11px] font-mono-num text-[#c89b3c] shrink-0">
                        ({clue.x}, {clue.y})
                      </span>
                    </div>
                  ))}
                </div>
              )}
              {(selectedZoneId === activeZoneId || exploredPct > 0) ? (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                  {zone.portals.map((pt) => (
                    <div
                      key={pt.id}
                      className="bg-[#111317] border border-[#242a36] rounded px-3 py-2 flex items-center justify-between gap-2"
                    >
                      <div className="flex items-center gap-2 min-w-0">
                        <Compass className="w-3.5 h-3.5 text-[#38bdf8] shrink-0" />
                        <span className="text-[#e7e5e0] font-medium truncate">
                          {pt.direction} Road → {pt.label}
                        </span>
                      </div>
                      <span className="text-[11px] font-mono-num text-[#8f96a3] shrink-0">
                        ({pt.x}, {pt.y})
                      </span>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="bg-[#111317] border border-dashed border-[#242a36] rounded px-4 py-3 text-center text-xs text-[#8f96a3]">
                  Uncharted region — travel here to map border roads and sites.
                </div>
              )}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {visibleLandmarks.map((lm) => (
                  <div
                    key={lm.id}
                    className="bg-[#111317] border border-[#242a36] rounded px-3 py-2 flex items-center justify-between gap-2"
                  >
                    <div className="flex items-center gap-2 min-w-0">
                      <MapPin
                        className={`w-3.5 h-3.5 shrink-0 ${
                          lm.isSecret
                            ? 'text-[#38bdf8]'
                            : lm.discovered
                              ? 'text-[#c89b3c]'
                              : 'text-[#525966]'
                        }`}
                      />
                      <span className={lm.discovered ? 'text-[#f5e6c4] truncate' : 'text-[#7b8291] truncate'}>
                        {lm.discovered
                          ? `${lm.name}${lm.isSecret ? ' · Secret' : ''}`
                          : `Uncharted (${getSectorDirection(lm.x, lm.y, map.width)})`}
                      </span>
                    </div>
                    {lm.discovered && (
                      <span className="text-[11px] font-mono-num text-[#8f96a3] shrink-0">
                        ({lm.x}, {lm.y})
                      </span>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
});

