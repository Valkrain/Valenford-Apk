import { useEffect, useRef } from 'react';
import { drawPixelCharacter, drawPixelItem } from '../game/pixelRenderer';
import { CharacterAppearance, EquipSlot, GameItem, ItemVisuals } from '../game/types';

interface CharacterPreviewProps {
  appearance: CharacterAppearance;
  equipment: Partial<Record<EquipSlot, GameItem>>;
  width?: number;
  height?: number;
  pixelSize?: number;
  animate?: boolean;
}

export function CharacterPaperdollCanvas({
  appearance,
  equipment,
  width = 160,
  height = 180,
  pixelSize = 6,
  animate = true,
}: CharacterPreviewProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let raf = 0;
    const render = (t: number) => {
      ctx.imageSmoothingEnabled = false;
      ctx.clearRect(0, 0, width, height);

      // Subtle stone pedestal under feet scaled to pixelSize
      const pedRx = Math.round(pixelSize * 8.2);
      const pedRy = Math.round(pixelSize * 2.1);
      const pedY = height - Math.round(pixelSize * 2.8);
      const charCy = height - Math.round(pixelSize * 3.6);

      ctx.fillStyle = '#20242e';
      ctx.beginPath();
      ctx.ellipse(width / 2, pedY, pedRx, pedRy, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = '#333a4a';
      ctx.lineWidth = 1;
      ctx.stroke();

      drawPixelCharacter(ctx, width / 2, charCy, pixelSize, appearance, equipment, {
        time: animate ? t / 1000 : 0,
        walkPhase: animate ? Math.sin(t / 450) * 0.25 : 0,
      });

      if (animate) {
        raf = requestAnimationFrame(render);
      }
    };

    raf = requestAnimationFrame(render);
    return () => cancelAnimationFrame(raf);
  }, [appearance, equipment, width, height, pixelSize, animate]);

  return (
    <canvas
      ref={canvasRef}
      width={width}
      height={height}
      className="pixelated mx-auto block"
    />
  );
}

interface ItemPreviewProps {
  visuals: ItemVisuals;
  size?: number;
  pixelSize?: number;
}

export function ItemPixelCanvas({ visuals, size = 64, pixelSize = 3 }: ItemPreviewProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    ctx.imageSmoothingEnabled = false;
    ctx.clearRect(0, 0, size, size);
    drawPixelItem(ctx, visuals, size / 2, size / 2, pixelSize);
  }, [visuals, size, pixelSize]);

  return (
    <canvas
      ref={canvasRef}
      width={size}
      height={size}
      className="pixelated block"
    />
  );
}
