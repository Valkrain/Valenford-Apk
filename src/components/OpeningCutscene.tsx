import { useEffect, useRef, useState } from 'react';
import { FastForward, Sparkles } from 'lucide-react';
import { sfx } from '../game/sound';

interface OpeningCutsceneProps {
  onComplete: () => void;
}

interface SparkParticle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  size: number;
  life: number;
  maxLife: number;
  heat: number; // 1 = white-hot, 0.5 = gold/orange, 0 = dark ember
  bounces: number;
}

interface ShockwaveRing {
  x: number;
  y: number;
  radius: number;
  maxRadius: number;
  alpha: number;
  color: string;
}

interface AmbientEmber {
  x: number;
  y: number;
  vx: number;
  vy: number;
  size: number;
  alpha: number;
  phase: number;
}

// Strike timestamps in seconds from start of cutscene
const STRIKE_TIMES = [1.55, 2.75, 3.95] as const;
const AUTO_COMPLETE_TIME = 7.4;

export function OpeningCutscene({ onComplete }: OpeningCutsceneProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [strikeCount, setStrikeCount] = useState<0 | 1 | 2 | 3>(0);
  const [StrikeAges, setStrikeAges] = useState<[number, number, number]>([0, 0, 0]);
  const [titleRevealed, setTitleRevealed] = useState(false);
  const [fadingOut, setFadingOut] = useState(false);
  const completedRef = useRef(false);

  const triggerComplete = () => {
    if (completedRef.current) return;
    completedRef.current = true;
    setFadingOut(true);
    window.setTimeout(() => {
      onComplete();
    }, 480);
  };

  useEffect(() => {
    const t = window.setTimeout(() => setTitleRevealed(true), 80);
    return () => clearTimeout(t);
  }, []);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      sfx.unlock();
      if (e.key === 'Escape' || e.key === ' ' || e.key === 'Enter') {
        e.preventDefault();
        triggerComplete();
      }
    };
    const onPointerDown = () => {
      sfx.unlock();
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('pointerdown', onPointerDown, { once: true });
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('pointerdown', onPointerDown);
    };
  });

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const startTime = performance.now();
    const triggeredStrikes = [false, false, false];
    const strikeTriggerTimes = [0, 0, 0];
    const sparks: SparkParticle[] = [];
    const rings: ShockwaveRing[] = [];
    const ambientEmbers: AmbientEmber[] = Array.from({ length: 34 }, () => ({
      x: Math.random() * 520,
      y: Math.random() * 320,
      vx: (Math.random() - 0.5) * 14,
      vy: -14 - Math.random() * 24,
      size: 1.2 + Math.random() * 2.1,
      alpha: 0.25 + Math.random() * 0.55,
      phase: Math.random() * Math.PI * 2,
    }));

    let shakeIntensity = 0;
    let flashIntensity = 0;
    let lastFrameTime = startTime;
    let rafId = 0;

    const spawnStrikeSparks = (originX: number, originY: number, intensity: 1 | 2 | 3) => {
      const count = intensity === 3 ? 95 : intensity === 2 ? 68 : 52;
      const speedMult = intensity === 3 ? 1.32 : intensity === 2 ? 1.12 : 1.0;

      for (let i = 0; i < count; i++) {
        // Fan upward and outward from the anvil face
        const spreadAngle = -Math.PI * 0.5 + (Math.random() - 0.5) * Math.PI * 0.92;
        const speed = (95 + Math.random() * 260) * speedMult;
        sparks.push({
          x: originX + (Math.random() - 0.5) * 28,
          y: originY - Math.random() * 4,
          vx: Math.cos(spreadAngle) * speed,
          vy: Math.sin(spreadAngle) * speed - 25,
          size: intensity === 3 ? 1.6 + Math.random() * 3.0 : 1.3 + Math.random() * 2.4,
          life: 0,
          maxLife: 0.45 + Math.random() * 0.85,
          heat: 1.0,
          bounces: 0,
        });
      }

      rings.push({
        x: originX,
        y: originY,
        radius: 8,
        maxRadius: intensity === 3 ? 195 : intensity === 2 ? 145 : 115,
        alpha: intensity === 3 ? 0.95 : 0.78,
        color: intensity === 3 ? '#fef08a' : '#fb923c',
      });

      if (intensity === 3) {
        rings.push({
          x: originX,
          y: originY,
          radius: 4,
          maxRadius: 250,
          alpha: 0.65,
          color: '#f59e0b',
        });
      }
    };

    /**
     * Computes hammer angle in radians given elapsed time `t`.
     * 0 rad = hammer resting flat on the anvil face.
     * Positive angle = raised up & back to the right Ready to strike.
     */
    const getHammerAngle = (t: number): { angle: number; motionBlur: number } => {
      for (let i = 0; i < STRIKE_TIMES.length; i++) {
        const tStrike = STRIKE_TIMES[i];
        const windupStart = tStrike - 0.72;
        const apexTime = tStrike - 0.14;

        if (t >= windupStart && t < apexTime) {
          // Smoothly raise hammer to apex
          const u = (t - windupStart) / (apexTime - windupStart);
          const eased = 1 - Math.pow(1 - u, 2.2);
          const restAngle = i === 0 ? 0.35 : 0.16;
          const peakAngle = i === 2 ? 1.48 : i === 1 ? 1.28 : 1.15;
          return {
            angle: restAngle + (peakAngle - restAngle) * eased,
            motionBlur: 0,
          };
        }

        if (t >= apexTime && t <= tStrike) {
          // Fast whip-down strike
          const u = (t - apexTime) / (tStrike - apexTime);
          const eased = u * u * u;
          const peakAngle = i === 2 ? 1.48 : i === 1 ? 1.28 : 1.15;
          return {
            angle: peakAngle * (1 - eased),
            motionBlur: Math.sin(u * Math.PI),
          };
        }

        if (t > tStrike && t < tStrike + 0.38) {
          // Rebound bounce off the anvil face
          const u = (t - tStrike) / 0.38;
          const reboundPeak = i === 2 ? 0.32 : 0.22;
          const bounce = Math.sin(u * Math.PI) * reboundPeak + u * 0.16;
          return {
            angle: bounce,
            motionBlur: 0,
          };
        }
      }

      // Before first windup
      if (t < STRIKE_TIMES[0] - 0.72) {
        return { angle: 0.35 + Math.sin(t * 2.5) * 0.03, motionBlur: 0 };
      }

      // After third strike settles: rest proudly slightly raised
      return { angle: 0.22, motionBlur: 0 };
    };

    const render = (now: number) => {
      const dt = Math.min(0.05, (now - lastFrameTime) / 1000);
      lastFrameTime = now;
      const elapsed = (now - startTime) / 1000;

      // Check if any of the 3 strikes just occurred
      for (let i = 0; i < 3; i++) {
        if (!triggeredStrikes[i] && elapsed >= STRIKE_TIMES[i]) {
          triggeredStrikes[i] = true;
          strikeTriggerTimes[i] = elapsed;
          const strikeNum = (i + 1) as 1 | 2 | 3;
          setStrikeCount(strikeNum);
          sfx.anvilStrike(strikeNum);
          shakeIntensity = strikeNum === 3 ? 13 : strikeNum === 2 ? 8.5 : 6.5;
          flashIntensity = strikeNum === 3 ? 0.95 : strikeNum === 2 ? 0.7 : 0.55;
          spawnStrikeSparks(260, 174, strikeNum);
        }
      }

      // Update React word cooling ages for subtle CSS glow transitions
      setStrikeAges([
        triggeredStrikes[0] ? elapsed - strikeTriggerTimes[0] : 0,
        triggeredStrikes[1] ? elapsed - strikeTriggerTimes[1] : 0,
        triggeredStrikes[2] ? elapsed - strikeTriggerTimes[2] : 0,
      ]);

      if (elapsed >= AUTO_COMPLETE_TIME && !completedRef.current) {
        triggerComplete();
      }

      // Logical canvas dimensions: 520 x 280
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const logicalW = 520;
      const logicalH = 280;
      if (canvas.width !== logicalW * dpr || canvas.height !== logicalH * dpr) {
        canvas.width = logicalW * dpr;
        canvas.height = logicalH * dpr;
      }

      ctx.save();
      ctx.scale(dpr, dpr);
      ctx.clearRect(0, 0, logicalW, logicalH);

      // Decay camera shake & flash
      shakeIntensity = Math.max(0, shakeIntensity - dt * 36);
      flashIntensity = Math.max(0, flashIntensity - dt * 2.8);

      const shakeX = shakeIntensity > 0 ? (Math.random() - 0.5) * shakeIntensity * 1.6 : 0;
      const shakeY = shakeIntensity > 0 ? (Math.random() - 0.5) * shakeIntensity * 1.4 : 0;
      ctx.translate(shakeX, shakeY);

      const anvilCenterX = 250;
      const anvilTopY = 176;
      const floorY = 252;

      // 1. Deep Hearth Back-Glow behind the Anvil
      const forgePulse = 0.85 + Math.sin(elapsed * 4.2) * 0.12 + flashIntensity * 0.45;
      const hearthGrad = ctx.createRadialGradient(
        anvilCenterX,
        anvilTopY + 6,
        10,
        anvilCenterX,
        anvilTopY + 6,
        205
      );
      hearthGrad.addColorStop(0, `rgba(251, 146, 60, ${Math.min(0.62, 0.24 * forgePulse + flashIntensity * 0.35)})`);
      hearthGrad.addColorStop(0.45, `rgba(217, 119, 6, ${0.12 * forgePulse})`);
      hearthGrad.addColorStop(1, 'rgba(15, 17, 21, 0)');
      ctx.fillStyle = hearthGrad;
      ctx.fillRect(0, 0, logicalW, logicalH);

      // 2. Rising Ambient Hearth Embers
      for (const emb of ambientEmbers) {
        emb.x += (emb.vx + Math.sin(elapsed * 2 + emb.phase) * 8) * dt;
        emb.y += emb.vy * dt;
        if (emb.y < 10) {
          emb.y = floorY - 5;
          emb.x = 90 + Math.random() * 340;
        }
        ctx.fillStyle = `rgba(251, 191, 36, ${emb.alpha * (0.6 + 0.4 * Math.sin(elapsed * 3 + emb.phase))})`;
        ctx.beginPath();
        ctx.arc(emb.x, emb.y, emb.size, 0, Math.PI * 2);
        ctx.fill();
      }

      // 3. Stone Forge Floor & Shadow
      const floorGrad = ctx.createLinearGradient(60, floorY, 460, floorY);
      floorGrad.addColorStop(0, 'rgba(38, 43, 56, 0)');
      floorGrad.addColorStop(0.25, 'rgba(58, 65, 82, 0.75)');
      floorGrad.addColorStop(0.5, 'rgba(200, 155, 60, 0.45)');
      floorGrad.addColorStop(0.75, 'rgba(58, 65, 82, 0.75)');
      floorGrad.addColorStop(1, 'rgba(38, 43, 56, 0)');
      ctx.fillStyle = floorGrad;
      ctx.fillRect(60, floorY, 400, 2);

      // Anvil Base Shadow
      ctx.fillStyle = 'rgba(5, 6, 9, 0.75)';
      ctx.beginPath();
      ctx.ellipse(anvilCenterX, floorY + 1, 78, 9, 0, 0, Math.PI * 2);
      ctx.fill();

      // 4. Heavy Oak Timber Block & Iron Straps under Anvil
      const stumpTop = 216;
      const stumpH = floorY - stumpTop;
      const stumpGrad = ctx.createLinearGradient(anvilCenterX - 48, stumpTop, anvilCenterX + 48, stumpTop);
      stumpGrad.addColorStop(0, '#231710');
      stumpGrad.addColorStop(0.35, '#3b261a');
      stumpGrad.addColorStop(0.7, '#2d1d14');
      stumpGrad.addColorStop(1, '#1a110b');
      ctx.fillStyle = stumpGrad;
      ctx.fillRect(anvilCenterX - 46, stumpTop, 92, stumpH);

      // Wood grain lines
      ctx.strokeStyle = 'rgba(18, 11, 7, 0.65)';
      ctx.lineWidth = 1.5;
      for (const gx of [-28, -10, 12, 30]) {
        ctx.beginPath();
        ctx.moveTo(anvilCenterX + gx, stumpTop + 2);
        ctx.lineTo(anvilCenterX + gx, floorY - 1);
        ctx.stroke();
      }

      // Iron hoop band & rivets on oak block
      ctx.fillStyle = '#252a36';
      ctx.fillRect(anvilCenterX - 48, stumpTop + 10, 96, 7);
      ctx.fillStyle = '#687387';
      for (const rx of [-36, -12, 12, 36]) {
        ctx.fillRect(anvilCenterX + rx - 1.5, stumpTop + 12, 3, 3);
      }

      // 5. Forged Steel Horned Anvil
      // Anvil Feet
      ctx.fillStyle = '#1f2430';
      ctx.beginPath();
      ctx.moveTo(anvilCenterX - 52, stumpTop + 1);
      ctx.lineTo(anvilCenterX - 36, stumpTop - 12);
      ctx.lineTo(anvilCenterX + 36, stumpTop - 12);
      ctx.lineTo(anvilCenterX + 52, stumpTop + 1);
      ctx.closePath();
      ctx.fill();

      // Anvil Waist / Pillar
      const waistGrad = ctx.createLinearGradient(anvilCenterX - 36, anvilTopY, anvilCenterX + 36, stumpTop);
      waistGrad.addColorStop(0, '#3e4656');
      waistGrad.addColorStop(0.5, '#282e3b');
      waistGrad.addColorStop(1, '#1b1f29');
      ctx.fillStyle = waistGrad;
      ctx.beginPath();
      ctx.moveTo(anvilCenterX - 36, stumpTop - 11);
      ctx.quadraticCurveTo(anvilCenterX - 22, anvilTopY + 26, anvilCenterX - 40, anvilTopY + 14);
      ctx.lineTo(anvilCenterX + 44, anvilTopY + 14);
      ctx.quadraticCurveTo(anvilCenterX + 22, anvilTopY + 26, anvilCenterX + 36, stumpTop - 11);
      ctx.closePath();
      ctx.fill();

      // Anvil Horn (left side) & Heel (right side) & Face
      const bodyGrad = ctx.createLinearGradient(anvilCenterX - 92, anvilTopY, anvilCenterX + 78, anvilTopY + 18);
      bodyGrad.addColorStop(0, '#4f596d');
      bodyGrad.addColorStop(0.35, '#677389');
      bodyGrad.addColorStop(0.7, '#3b4354');
      bodyGrad.addColorStop(1, '#262b37');
      ctx.fillStyle = bodyGrad;
      ctx.beginPath();
      // Left pointed horn tip
      ctx.moveTo(anvilCenterX - 94, anvilTopY + 6);
      ctx.quadraticCurveTo(anvilCenterX - 65, anvilTopY, anvilCenterX - 46, anvilTopY);
      // Flat top working face
      ctx.lineTo(anvilCenterX + 72, anvilTopY);
      // Right heel overhang
      ctx.lineTo(anvilCenterX + 72, anvilTopY + 13);
      ctx.lineTo(anvilCenterX + 44, anvilTopY + 16);
      ctx.lineTo(anvilCenterX - 42, anvilTopY + 16);
      // Underside of horn
      ctx.quadraticCurveTo(anvilCenterX - 66, anvilTopY + 16, anvilCenterX - 94, anvilTopY + 6);
      ctx.closePath();
      ctx.fill();

      // Specular highlight along top steel edge of the anvil
      ctx.fillStyle = flashIntensity > 0.1 ? '#fef08a' : '#9aa6bc';
      ctx.fillRect(anvilCenterX - 46, anvilTopY, 118, 2.5);

      // Golden Maker's Rune engraved on the anvil waist (glows with heat on strikes)
      const runeGlow = 0.35 + (triggeredStrikes[2] ? 0.65 : triggeredStrikes[1] ? 0.45 : triggeredStrikes[0] ? 0.3 : 0) + flashIntensity * 0.5;
      ctx.strokeStyle = `rgba(245, 180, 60, ${Math.min(1, runeGlow)})`;
      ctx.lineWidth = 1.8;
      ctx.beginPath();
      ctx.moveTo(anvilCenterX, anvilTopY + 17);
      ctx.lineTo(anvilCenterX - 7, anvilTopY + 25);
      ctx.lineTo(anvilCenterX, anvilTopY + 33);
      ctx.lineTo(anvilCenterX + 7, anvilTopY + 25);
      ctx.closePath();
      ctx.stroke();

      // 6. Glowing Molten Steel Blade Billet on the Anvil Face
      // Elongates slightly as each strike forges it into a blade
      const forgedProgress = (triggeredStrikes[0] ? 1 : 0) + (triggeredStrikes[1] ? 1 : 0) + (triggeredStrikes[2] ? 1 : 0);
      const billetLen = 52 + forgedProgress * 9;
      const billetX = anvilCenterX - 18;
      const billetY = anvilTopY - 5;

      // Radiant orange/gold heat aura around billet
      const billetAura = ctx.createRadialGradient(
        billetX + billetLen * 0.45,
        billetY,
        2,
        billetX + billetLen * 0.45,
        billetY,
        42 + flashIntensity * 35
      );
      billetAura.addColorStop(0, 'rgba(255, 251, 235, 0.95)');
      billetAura.addColorStop(0.35, 'rgba(251, 146, 60, 0.65)');
      billetAura.addColorStop(1, 'rgba(251, 146, 60, 0)');
      ctx.fillStyle = billetAura;
      ctx.beginPath();
      ctx.ellipse(billetX + billetLen * 0.45, billetY + 2, 46 + forgedProgress * 5, 16, 0, 0, Math.PI * 2);
      ctx.fill();

      // Billet / Forged Blade body
      const billetGrad = ctx.createLinearGradient(billetX, billetY, billetX + billetLen, billetY);
      billetGrad.addColorStop(0, '#fb923c');
      billetGrad.addColorStop(0.45, '#fef08a');
      billetGrad.addColorStop(0.75, '#fffbeb');
      billetGrad.addColorStop(1, '#f97316');
      ctx.fillStyle = billetGrad;
      ctx.beginPath();
      ctx.moveTo(billetX, billetY + 5);
      ctx.lineTo(billetX, billetY + 1);
      ctx.lineTo(billetX + billetLen - 10, billetY);
      ctx.lineTo(billetX + billetLen + 4, billetY + 3);
      ctx.lineTo(billetX + billetLen - 8, billetY + 5);
      ctx.closePath();
      ctx.fill();

      // 7. Shockwave Rings on Impact
      for (let i = rings.length - 1; i >= 0; i--) {
        const r = rings[i];
        r.radius += (r.maxRadius - r.radius) * Math.min(1, dt * 8.5);
        r.alpha -= dt * 1.65;
        if (r.alpha <= 0.01) {
          rings.splice(i, 1);
          continue;
        }
        ctx.save();
        ctx.strokeStyle = r.color;
        ctx.globalAlpha = Math.max(0, r.alpha);
        ctx.lineWidth = 2.2;
        ctx.beginPath();
        ctx.ellipse(r.x, r.y, r.radius, r.radius * 0.42, 0, 0, Math.PI * 2);
        ctx.stroke();
        ctx.restore();
      }

      // 8. Blacksmith Hammer (Pivots around right-side handle grip)
      const { angle: hammerAngle, motionBlur } = getHammerAngle(elapsed);
      const pivotX = anvilCenterX + 128;
      const pivotY = anvilTopY - 6;

      ctx.save();
      ctx.translate(pivotX, pivotY);
      ctx.rotate(hammerAngle);

      // Motion blur trail during fast downward swing
      if (motionBlur > 0.15) {
        ctx.save();
        ctx.rotate(0.24 * motionBlur);
        ctx.globalAlpha = 0.28 * motionBlur;
        ctx.fillStyle = '#fde68a';
        ctx.fillRect(-142, -26, 36, 44);
        ctx.restore();
      }

      // Ashwood Hammer Handle
      const handleGrad = ctx.createLinearGradient(-128, -5, 16, 5);
      handleGrad.addColorStop(0, '#78472a');
      handleGrad.addColorStop(0.5, '#5c341d');
      handleGrad.addColorStop(1, '#361d0f');
      ctx.fillStyle = handleGrad;
      ctx.beginPath();
      ctx.roundRect(-124, -4.5, 136, 9, 3);
      ctx.fill();

      // Leather grip wraps near pivot end
      ctx.fillStyle = '#24150c';
      for (const gx of [-22, -12, -2, 8]) {
        ctx.fillRect(gx, -5, 4, 10);
      }

      // Gold collar where handle meets hammer head
      ctx.fillStyle = '#c89b3c';
      ctx.fillRect(-130, -6.5, 14, 13);

      // Heavy Forged Steel Hammer Head (centered at x = -123 relative to pivot, so it hits anvilX = 260)
      const headGrad = ctx.createLinearGradient(-142, -24, -104, 24);
      headGrad.addColorStop(0, '#7c889e');
      headGrad.addColorStop(0.45, '#475063');
      headGrad.addColorStop(1, '#232834');
      ctx.fillStyle = headGrad;
      ctx.beginPath();
      // Main rectangular striking block with beveled edges
      ctx.moveTo(-140, -18);
      ctx.lineTo(-106, -15);
      ctx.lineTo(-104, 20);
      ctx.lineTo(-142, 20);
      ctx.closePath();
      ctx.fill();

      // Gold inlay trim on hammer cheek
      ctx.strokeStyle = '#d4a646';
      ctx.lineWidth = 1.5;
      ctx.strokeRect(-133, -9, 20, 22);

      // Bottom striking face highlight
      ctx.fillStyle = '#cbd5e1';
      ctx.fillRect(-142, 18, 38, 3.5);

      ctx.restore();

      // 9. Impact Core Flash
      if (flashIntensity > 0.02) {
        const flashGrad = ctx.createRadialGradient(260, anvilTopY - 3, 2, 260, anvilTopY - 3, 88);
        flashGrad.addColorStop(0, `rgba(255, 255, 255, ${flashIntensity})`);
        flashGrad.addColorStop(0.3, `rgba(254, 240, 138, ${flashIntensity * 0.85})`);
        flashGrad.addColorStop(0.65, `rgba(249, 115, 22, ${flashIntensity * 0.45})`);
        flashGrad.addColorStop(1, 'rgba(249, 115, 22, 0)');
        ctx.fillStyle = flashGrad;
        ctx.beginPath();
        ctx.arc(260, anvilTopY - 3, 88, 0, Math.PI * 2);
        ctx.fill();
      }

      // 10. Physics Forge Sparks (with velocity streaks and floor bounce)
      for (let i = sparks.length - 1; i >= 0; i--) {
        const sp = sparks[i];
        sp.life += dt;
        if (sp.life >= sp.maxLife) {
          sparks.splice(i, 1);
          continue;
        }

        const prevX = sp.x;
        const prevY = sp.y;

        sp.vy += 490 * dt; // Gravity
        sp.vx *= 1 - 0.55 * dt; // Air drag
        sp.x += sp.vx * dt;
        sp.y += sp.vy * dt;

        // Bounce off stone forge floor
        if (sp.y >= floorY && sp.vy > 0) {
          sp.y = floorY;
          sp.vy = -sp.vy * (0.35 + Math.random() * 0.2);
          sp.vx *= 0.72;
          sp.bounces += 1;
        }

        const lifeRatio = 1 - sp.life / sp.maxLife;
        let color = '#fb923c';
        if (lifeRatio > 0.78) {
          color = '#fffbeb'; // White-hot core
        } else if (lifeRatio > 0.48) {
          color = '#fde047'; // Bright yellow-gold
        } else if (lifeRatio > 0.22) {
          color = '#f97316'; // Molten orange
        } else {
          color = '#dc2626'; // Cooling red ember
        }

        ctx.save();
        ctx.globalAlpha = Math.min(1, lifeRatio * 1.35);
        ctx.strokeStyle = color;
        ctx.lineWidth = sp.size;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(prevX, prevY);
        ctx.lineTo(sp.x, sp.y);
        ctx.stroke();
        ctx.restore();
      }

      ctx.restore();
      rafId = window.requestAnimationFrame(render);
    };

    rafId = window.requestAnimationFrame(render);
    return () => window.cancelAnimationFrame(rafId);
  }, []);

  const words: { text: string; index: 1 | 2 | 3 }[] = [
    { text: 'FORGE', index: 1 },
    { text: 'YOUR', index: 2 },
    { text: 'FATE', index: 3 },
  ];

  return (
    <div
      onClick={() => {
        if (strikeCount >= 3) {
          triggerComplete();
        }
      }}
      className={`fixed inset-0 z-50 h-[100dvh] w-full bg-[#090b0f] text-[#e7e5e0] flex flex-col items-center justify-between px-4 py-6 sm:py-10 select-none overflow-hidden transition-opacity duration-500 ${
        fadingOut ? 'opacity-0 pointer-events-none' : 'opacity-100'
      }`}
    >
      {/* Subtle radial vignette and warm forge underglow */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            'radial-gradient(circle at 50% 54%, rgba(200, 155, 60, 0.12) 0%, rgba(15, 17, 21, 0.78) 58%, rgba(7, 8, 12, 0.98) 100%)',
        }}
      />

      {/* TOP SECTION: Crisp Stylized "VALENFORD" Title Banner */}
      <header
        className={`relative z-10 flex flex-col items-center text-center pt-1 sm:pt-3 transition-all duration-1000 ease-out ${
          titleRevealed ? 'opacity-100 translate-y-0' : 'opacity-0 -translate-y-4'
        }`}
      >
        {/* Top Ornamental Filigree Rule */}
        <div className="flex items-center gap-3 mb-2">
          <span className="h-[1px] w-12 sm:w-24 bg-gradient-to-r from-transparent via-[#8a6a26] to-[#c89b3c]" />
          <Sparkles className="w-3.5 h-3.5 text-[#c89b3c]" />
          <span className="text-[10px] sm:text-xs uppercase tracking-[0.34em] text-[#a89f8d] font-semibold">
            Chronicles of the Anvil
          </span>
          <Sparkles className="w-3.5 h-3.5 text-[#c89b3c]" />
          <span className="h-[1px] w-12 sm:w-24 bg-gradient-to-l from-transparent via-[#8a6a26] to-[#c89b3c]" />
        </div>

        {/* Main Crisp Stylized Lettering: VALENFORD */}
        <div className="relative px-4">
          <h1
            className="font-display text-4xl sm:text-6xl md:text-7xl font-bold uppercase tracking-[0.22em] text-transparent bg-clip-text bg-gradient-to-b from-[#fff8e1] via-[#e4b856] to-[#9c6b1c] transition-all duration-300"
            style={{
              filter:
                strikeCount === 3
                  ? 'drop-shadow(0 4px 18px rgba(245, 158, 11, 0.55)) drop-shadow(0 2px 2px rgba(0, 0, 0, 0.95))'
                  : 'drop-shadow(0 3px 10px rgba(200, 155, 60, 0.28)) drop-shadow(0 2px 2px rgba(0, 0, 0, 0.95))',
            }}
          >
            VALENFORD
          </h1>
        </div>

        {/* Bottom Chiseled Divider Line */}
        <div className="mt-2.5 flex items-center gap-2">
          <span className="h-[1px] w-20 sm:w-36 bg-gradient-to-r from-transparent to-[#c89b3c]/70" />
          <span
            className={`w-2 h-2 rotate-45 border border-[#c89b3c] transition-colors duration-300 ${
              strikeCount >= 3 ? 'bg-[#fef08a]' : 'bg-[#161920]'
            }`}
          />
          <span className="h-[1px] w-20 sm:w-36 bg-gradient-to-l from-transparent to-[#c89b3c]/70" />
        </div>
      </header>

      {/* CENTER SECTION: Hammer & Anvil Canvas + "FORGE YOUR FATE" Word Reveal */}
      <main className="relative z-10 flex-1 min-h-0 w-full max-w-2xl flex flex-col items-center justify-center my-auto">
        <div className="w-full flex items-center justify-center">
          <canvas
            ref={canvasRef}
            className="w-full max-w-[520px] h-auto aspect-[520/280] pointer-events-none"
          />
        </div>

        {/* "FORGE YOUR FATE" — Each Hammer Strike Brings Forth One Word */}
        <div className="mt-2 sm:mt-4 min-h-[64px] sm:min-h-[76px] flex flex-wrap items-center justify-center gap-x-4 sm:gap-x-6 gap-y-2 px-4 text-center">
          {words.map(({ text, index }) => {
            const visible = strikeCount >= index;
            const age = StrikeAges[index - 1] ?? 0;
            const isWhiteHot = visible && age < 0.26;
            const isCoolingMolten = visible && age >= 0.26 && age < 0.65;

            return (
              <div
                key={text}
                className={`transition-all duration-150 ${
                  visible
                    ? 'opacity-100 scale-100 translate-y-0'
                    : 'opacity-0 scale-125 translate-y-3 pointer-events-none'
                }`}
              >
                <span
                  className={`font-display text-2xl sm:text-4xl md:text-[42px] font-bold tracking-[0.18em] uppercase inline-block transition-colors duration-300 ${
                    isWhiteHot
                      ? 'text-[#fffbeb]'
                      : isCoolingMolten
                      ? 'text-[#fdba74]'
                      : 'text-[#f5e6c4]'
                  }`}
                  style={{
                    textShadow: isWhiteHot
                      ? '0 0 24px rgba(255, 251, 235, 0.95), 0 0 42px rgba(249, 115, 22, 0.9), 0 2px 4px rgba(0, 0, 0, 0.95)'
                      : isCoolingMolten
                      ? '0 0 18px rgba(251, 146, 60, 0.75), 0 2px 4px rgba(0, 0, 0, 0.95)'
                      : '0 0 14px rgba(200, 155, 60, 0.42), 0 2px 3px rgba(0, 0, 0, 0.95)',
                  }}
                >
                  {text}
                </span>
              </div>
            );
          })}
        </div>
      </main>

      {/* BOTTOM SECTION: Strike Progress Pips & Skip / Continue Controls */}
      <footer className="relative z-10 w-full max-w-xl flex items-center justify-between gap-4 pt-2">
        {/* Three Anvil Strike Indicators */}
        <div className="flex items-center gap-2">
          {[1, 2, 3].map((idx) => {
            const active = strikeCount >= idx;
            return (
              <span
                key={idx}
                className={`h-2 w-2 rotate-45 border transition-all duration-200 ${
                  active
                    ? 'bg-[#c89b3c] border-[#fef08a] shadow-[0_0_8px_rgba(245,158,11,0.8)] scale-110'
                    : 'bg-[#14171f] border-[#2e3444]'
                }`}
              />
            );
          })}
          <span className="ml-2 text-xs text-[#8f96a3]">
            {strikeCount >= 3 ? 'Click anywhere to begin' : 'The Anvil Awakens...'}
          </span>
        </div>

        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            triggerComplete();
          }}
          className="min-h-[38px] px-3.5 py-1.5 rounded-md border border-[#2d3342] bg-[#141821]/90 text-xs font-medium text-[#b4bac6] hover:text-[#f5e6c4] hover:border-[#c89b3c] transition-colors flex items-center gap-1.5"
        >
          <span>{strikeCount >= 3 ? 'Enter Valenford' : 'Skip Intro'}</span>
          <FastForward className="w-3.5 h-3.5" />
        </button>
      </footer>
    </div>
  );
}
