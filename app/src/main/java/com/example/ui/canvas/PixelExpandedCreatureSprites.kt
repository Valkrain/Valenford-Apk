package com.example.ui.canvas

import android.graphics.Canvas
import android.graphics.Color
import com.example.game.model.Enemy
import com.example.game.model.EnemyKind
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural pixel-art world sprites for the 10 expanded pet & boss species.
 * Uses the exact same integer-grid block aesthetic and lighting hooks as PixelCreatureSprites.kt.
 */
internal fun drawExpandedCreatureKind(
    canvas: Canvas,
    enemy: Enemy,
    oy: Float,
    p: Float,
    time: Float,
    flash: Boolean,
    r: (gx: Float, gy: Float, gw: Float, gh: Float, hex: String, alpha: Float) -> Unit,
) {
    when (enemy.kind) {
        EnemyKind.PEREGRINE_FALCON -> {
            val flap = sin(time * 12f + enemy.homeX.toFloat()) * 2.4f
            val slate = if (flash) "#ffffff" else "#475569"
            val darkWing = if (flash) "#ffffff" else "#1e293b"
            // Swept upper wing
            r(1.2f, 3.2f + flap * 0.45f, 5.4f, 3.2f, darkWing, 1f)
            r(2.0f, 4.4f + flap * 0.45f, 3.8f, 1.4f, "#94a3b8", 1f)
            // Body & cream barred chest
            r(3.2f, 6.4f, 5.8f, 3.4f, slate, 1f)
            r(5.2f, 7.6f, 3.4f, 2.0f, "#f1f5f9", 1f)
            // Tail feathers
            r(0.4f, 7.2f, 3.0f, 1.8f, darkWing, 1f)
            // Hooded head & hooked gold beak
            r(8.0f, 4.6f, 3.2f, 3.0f, darkWing, 1f)
            r(9.0f, 6.0f, 2.0f, 1.2f, "#f8fafc", 1f)
            r(11.0f, 5.4f, 1.8f, 1.1f, "#f59e0b", 1f)
            r(12.2f, 6.2f, 0.7f, 0.9f, "#d97706", 1f)
            r(9.8f, 5.2f, 0.8f, 0.8f, "#fbbf24", 1f)
            // Talons
            r(5.2f, 9.8f, 1.2f, 1.4f, "#f59e0b", 1f)
            r(7.2f, 9.8f, 1.2f, 1.4f, "#f59e0b", 1f)
        }

        EnemyKind.IRONBACK_BEAR -> {
            val fur = if (flash) "#ffffff" else "#4a3324"
            val darkFur = if (flash) "#ffffff" else "#2e1f16"
            val iron = if (flash) "#ffffff" else "#71717a"
            // Massive torso & hunched shoulders
            r(0.6f, 5.0f, 9.6f, 6.8f, fur, 1f)
            r(2.0f, 3.8f, 6.8f, 2.4f, iron, 1f)
            r(3.2f, 3.2f, 4.6f, 1.4f, "#a1a1aa", 1f)
            // Snout & head
            r(9.0f, 5.2f, 3.8f, 4.0f, fur, 1f)
            r(11.2f, 6.6f, 2.0f, 2.2f, "#785a46", 1f)
            r(9.4f, 3.8f, 1.4f, 1.6f, darkFur, 1f)
            r(12.5f, 6.8f, 0.9f, 0.9f, "#18181b", 1f)
            r(10.6f, 6.0f, 0.9f, 0.9f, "#fbbf24", 1f)
            // Heavy armored legs & claws
            r(1.4f, 11.4f, 2.4f, 3.4f, darkFur, 1f)
            r(7.8f, 11.4f, 2.4f, 3.4f, darkFur, 1f)
            r(1.2f, 14.2f, 2.6f, 0.8f, "#d4d4d8", 1f)
            r(7.8f, 14.2f, 2.6f, 0.8f, "#d4d4d8", 1f)
        }

        EnemyKind.STORMCREST_GRIFFIN -> {
            val wingY = sin(time * 9f + enemy.homeX.toFloat()) * 2.2f
            val body = if (flash) "#ffffff" else "#cbd5e1"
            val wing = if (flash) "#ffffff" else "#3b82f6"
            // Sweeping storm-blue wings with lightning tips
            r(0.2f, 1.0f + wingY * 0.45f, 6.4f, 4.6f, wing, 1f)
            r(1.0f, 2.0f + wingY * 0.45f, 4.8f, 2.2f, "#e2e8f0", 1f)
            r(-0.6f, 1.4f + wingY * 0.45f, 1.6f, 2.0f, "#38bdf8", 1f)
            // Lion hindquarters & eagle chest
            r(2.0f, 6.2f, 8.2f, 4.8f, body, 1f)
            r(6.6f, 5.4f, 3.8f, 5.2f, "#f8fafc", 1f)
            // Tail with storm tuft
            r(-1.6f, 7.6f, 3.8f, 1.4f, "#94a3b8", 1f)
            r(-2.4f, 7.0f, 1.4f, 2.4f, "#38bdf8", 1f)
            // Eagle head, golden crest & beak
            r(8.6f, 2.8f, 3.8f, 3.4f, "#f8fafc", 1f)
            r(7.4f, 1.6f, 2.8f, 1.4f, "#fbbf24", 1f)
            r(12.2f, 4.0f, 2.0f, 1.4f, "#f59e0b", 1f)
            r(10.6f, 3.6f, 1.0f, 1.0f, "#38bdf8", 1f)
            // Fore-talons & hind lion paws
            r(2.6f, 11.0f, 1.8f, 3.6f, "#94a3b8", 1f)
            r(7.8f, 11.0f, 1.8f, 3.6f, "#f59e0b", 1f)
        }

        EnemyKind.FROSTMANE_MANTICORE -> {
            val body = if (flash) "#ffffff" else "#334155"
            val ice = if (flash) "#ffffff" else "#67e8f9"
            val wingY = sin(time * 7.5f + enemy.homeY.toFloat()) * 1.6f
            // Bat-frost wings
            r(1.4f, 2.0f + wingY * 0.35f, 4.8f, 4.2f, "#1e3a5f", 1f)
            r(2.2f, 3.2f + wingY * 0.35f, 3.2f, 2.0f, "#38bdf8", 1f)
            // Muscular beast body
            r(1.8f, 6.4f, 8.4f, 5.0f, body, 1f)
            // Crystalline frost mane
            r(6.8f, 3.8f, 4.6f, 5.2f, ice, 1f)
            r(7.4f, 4.4f, 3.4f, 3.6f, "#e0f2fe", 1f)
            // Horned lion head
            r(8.8f, 4.8f, 3.6f, 3.2f, body, 1f)
            r(8.2f, 2.8f, 1.2f, 2.2f, "#bae6fd", 1f)
            r(10.8f, 5.6f, 1.0f, 1.0f, "#38bdf8", 1f)
            // Curving glacial scorpion tail
            r(-1.2f, 6.2f, 3.2f, 1.6f, "#475569", 1f)
            r(-1.8f, 2.8f, 1.6f, 4.0f, "#475569", 1f)
            r(-0.8f, 1.4f, 2.4f, 1.8f, ice, 1f)
            // Legs
            r(2.4f, 11.4f, 1.8f, 3.4f, "#1e293b", 1f)
            r(8.0f, 11.4f, 1.8f, 3.4f, "#1e293b", 1f)
        }

        EnemyKind.MOONVEIL_UNICORN -> {
            val coat = if (flash) "#ffffff" else "#f8fafc"
            val silver = if (flash) "#ffffff" else "#cbd5e1"
            val aura = if (flash) "#ffffff" else "#c4b5fd"
            // Celestial shimmer behind
            drawCircleFill(canvas, 0f, oy + 7.2f * p, 5.8f * p, Color.argb(55, 196, 181, 253))
            // Graceful equine body
            r(1.6f, 6.4f, 8.4f, 4.4f, coat, 1f)
            r(8.0f, 3.2f, 2.8f, 4.4f, coat, 1f)
            r(8.8f, 2.2f, 3.6f, 2.6f, coat, 1f)
            // Flowing moon-silver mane & tail
            r(6.6f, 3.2f, 1.8f, 4.2f, aura, 1f)
            r(-1.4f, 6.8f, 3.2f, 3.4f, aura, 1f)
            r(-2.0f, 8.2f, 1.6f, 2.4f, "#67e8f9", 1f)
            // Radiant spiraled horn
            r(11.2f, -0.4f, 1.1f, 3.0f, "#fef08a", 1f)
            r(11.6f, -1.6f, 0.8f, 1.4f, "#67e8f9", 1f)
            // Slender legs & starlit hooves
            r(2.2f, 10.8f, 1.3f, 4.0f, silver, 1f)
            r(8.0f, 10.8f, 1.3f, 4.0f, silver, 1f)
            r(2.1f, 14.2f, 1.5f, 0.9f, "#fde047", 1f)
            r(7.9f, 14.2f, 1.5f, 0.9f, "#fde047", 1f)
            r(10.8f, 3.0f, 0.9f, 0.9f, "#38bdf8", 1f)
        }

        EnemyKind.CINDERBORN_PHOENIX -> {
            val wingY = sin(time * 10.5f + enemy.homeX.toFloat()) * 2.6f
            val crimson = if (flash) "#ffffff" else "#dc2626"
            val flame = if (flash) "#ffffff" else "#f97316"
            val gold = if (flash) "#ffffff" else "#fde047"
            drawCircleFill(canvas, 0f, oy + 6.5f * p, 6.2f * p, Color.argb(72, 249, 115, 22))
            // Blazing sweeping wings
            r(-0.8f, 0.8f + wingY * 0.5f, 7.0f, 4.8f, crimson, 1f)
            r(0.2f, 2.0f + wingY * 0.5f, 5.4f, 2.6f, flame, 1f)
            r(1.2f, 2.8f + wingY * 0.5f, 3.2f, 1.2f, gold, 1f)
            // Radiant chest & body
            r(3.2f, 5.8f, 6.2f, 4.6f, crimson, 1f)
            r(5.2f, 6.8f, 3.8f, 2.8f, gold, 1f)
            // Trailing ember tail plumes
            r(-2.6f, 8.2f, 5.8f, 1.8f, flame, 1f)
            r(-3.4f, 9.6f, 4.6f, 1.2f, gold, 1f)
            // Crowned head & beak
            r(8.4f, 3.2f, 3.4f, 3.2f, crimson, 1f)
            r(7.0f, 1.2f, 3.2f, 2.0f, gold, 1f)
            r(11.6f, 4.2f, 2.0f, 1.2f, "#fbbf24", 1f)
            r(10.2f, 4.0f, 0.9f, 0.9f, "#fef08a", 1f)
        }

        EnemyKind.TIDEBOUND_LEVIATHAN -> {
            val wave = sin(time * 4.5f + enemy.homeY.toFloat()) * 1.1f
            val deep = if (flash) "#ffffff" else "#0f4c81"
            val scale = if (flash) "#ffffff" else "#0284c7"
            val glow = if (flash) "#ffffff" else "#22d3ee"
            // Coiled abyssal serpent body
            r(-1.6f, 8.6f + wave * 0.3f, 4.6f, 3.2f, deep, 1f)
            r(2.0f, 6.8f, 6.8f, 5.6f, deep, 1f)
            r(3.4f, 8.4f, 4.8f, 2.6f, scale, 1f)
            // Towering neck & horned sea-dragon head
            r(6.6f, 2.6f, 3.6f, 6.2f, deep, 1f)
            r(8.0f, 1.2f, 4.6f, 3.6f, scale, 1f)
            // Bioluminescent dorsal crest & gill vents
            r(4.8f, 2.2f, 2.0f, 4.6f, glow, 1f)
            r(7.2f, -0.4f, 1.6f, 2.0f, glow, 1f)
            r(9.6f, -0.2f, 1.4f, 1.6f, "#67e8f9", 1f)
            r(4.4f, 9.2f, 1.0f, 1.0f, glow, 1f)
            r(6.6f, 9.2f, 1.0f, 1.0f, glow, 1f)
            // Jaw & glowing eyes
            r(10.8f, 2.2f, 1.2f, 1.1f, "#fef08a", 1f)
            r(11.4f, 4.2f, 1.4f, 0.9f, "#e0f2fe", 1f)
        }

        EnemyKind.OBSIDIAN_BEHEMOTH -> {
            val rock = if (flash) "#ffffff" else "#18181b"
            val plate = if (flash) "#ffffff" else "#27272a"
            val magma = if (flash) "#ffffff" else "#f97316"
            val core = if (flash) "#ffffff" else "#fde047"
            // Colossal volcanic torso & jagged shoulder spires
            r(0.2f, 2.4f, 11.6f, 9.8f, rock, 1f)
            r(1.2f, 1.2f, 9.6f, 3.4f, plate, 1f)
            r(-0.6f, -0.8f, 2.6f, 3.8f, "#3f3f46", 1f)
            r(10.0f, -0.8f, 2.6f, 3.8f, "#3f3f46", 1f)
            // Glowing magma fissures across chest & fists
            r(4.6f, 4.8f, 2.8f, 3.0f, magma, 1f)
            r(5.3f, 5.5f, 1.4f, 1.6f, core, 1f)
            r(2.0f, 6.2f, 2.2f, 0.9f, magma, 1f)
            r(7.8f, 6.2f, 2.2f, 0.9f, magma, 1f)
            // Furnace eyes
            r(3.6f, 2.4f, 1.5f, 1.1f, core, 1f)
            r(7.0f, 2.4f, 1.5f, 1.1f, core, 1f)
            // Heavy pillar legs
            r(1.4f, 12.0f, 3.4f, 3.2f, plate, 1f)
            r(7.2f, 12.0f, 3.4f, 3.2f, plate, 1f)
        }

        EnemyKind.ASTRAL_SENTINEL -> {
            val orbit = cos(time * 3.8f + enemy.homeX.toFloat()) * 1.4f
            val plate = if (flash) "#ffffff" else "#e2e8f0"
            val gold = if (flash) "#ffffff" else "#f59e0b"
            val astral = if (flash) "#ffffff" else "#38bdf8"
            drawCircleFill(canvas, 0f, oy + 6.4f * p, 6.4f * p, Color.argb(65, 56, 189, 248))
            // Twin hovering starlight wing-blades
            r(-1.2f, 2.6f + orbit * 0.4f, 3.2f, 6.4f, astral, 1f)
            r(10.0f, 2.6f - orbit * 0.4f, 3.2f, 6.4f, astral, 1f)
            r(-0.4f, 3.8f + orbit * 0.4f, 1.6f, 4.0f, "#e0f2fe", 1f)
            r(10.8f, 3.8f - orbit * 0.4f, 1.6f, 4.0f, "#e0f2fe", 1f)
            // Floating celestial armor torso
            r(2.8f, 4.2f, 6.4f, 7.6f, plate, 1f)
            r(3.4f, 4.8f, 5.2f, 1.4f, gold, 1f)
            r(4.8f, 6.8f, 2.4f, 2.6f, astral, 1f)
            r(5.4f, 7.4f, 1.2f, 1.4f, "#fef08a", 1f)
            // Halo & crowned helm
            r(3.6f, 0.2f, 4.8f, 3.6f, plate, 1f)
            r(2.8f, -1.6f, 6.4f, 1.0f, gold, 1f)
            r(4.4f, 1.4f, 3.2f, 1.0f, astral, 1f)
        }

        EnemyKind.ELDER_VOID_DRAGON -> {
            val wingY = sin(time * 8.2f + enemy.homeX.toFloat()) * 2.5f
            val scales = if (flash) "#ffffff" else "#1e1b4b"
            val wingMembrane = if (flash) "#ffffff" else "#6d28d9"
            val voidGlow = if (flash) "#ffffff" else "#e879f9"
            drawCircleFill(canvas, 0f, oy + 6.0f * p, 7.0f * p, Color.argb(72, 168, 85, 247))
            // Massive swept void-nebula wings
            r(-2.0f, -0.4f + wingY * 0.5f, 7.8f, 5.6f, scales, 1f)
            r(-1.2f, 0.8f + wingY * 0.5f, 6.2f, 3.6f, wingMembrane, 1f)
            r(0.2f, 1.8f + wingY * 0.5f, 1.4f, 1.4f, voidGlow, 1f)
            r(2.8f, 2.4f + wingY * 0.5f, 1.2f, 1.2f, "#38bdf8", 1f)
            // Regal dragon body & glowing chest sigil
            r(2.2f, 5.6f, 7.8f, 5.4f, scales, 1f)
            r(4.2f, 8.8f, 4.8f, 2.0f, voidGlow, 1f)
            // Trailing star-void tail
            r(-3.2f, 8.4f, 5.6f, 2.0f, scales, 1f)
            r(-4.0f, 7.8f, 1.8f, 1.6f, voidGlow, 1f)
            // Long horned head & arcane eyes
            r(8.2f, 2.2f, 4.6f, 3.8f, scales, 1f)
            r(6.6f, 0.2f, 2.2f, 2.0f, "#c4b5fd", 1f)
            r(9.0f, -0.4f, 1.6f, 2.4f, "#c4b5fd", 1f)
            r(11.0f, 3.2f, 1.2f, 1.1f, "#fef08a", 1f)
            r(12.2f, 4.6f, 1.4f, 1.2f, "#312e81", 1f)
            // Claws
            r(2.6f, 11.0f, 2.0f, 3.4f, "#312e81", 1f)
            r(7.6f, 11.0f, 2.0f, 3.4f, "#312e81", 1f)
        }

        else -> {}
    }
}
