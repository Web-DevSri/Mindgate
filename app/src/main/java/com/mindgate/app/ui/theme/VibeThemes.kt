package com.mindgate.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * The complete set of design tokens for one vibe. This file is the single
 * source of truth referenced by CLAUDE.md — keep hex values in sync with the
 * design tables there. **Never hardcode these colors/fonts anywhere else.**
 * UI reads the active theme via [LocalVibeTheme].
 */
data class VibeTheme(
    val vibe: AppVibe,
    val label: String,
    val emoji: String,
    // Colors
    val background: Color,
    val surface1: Color,
    val surface2: Color,
    val borderColor: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val textFaint: Color,
    val glowColor: Color,
    val buttonGradient: List<Color>,
    val isLight: Boolean,
    // Typography
    val displayFont: FontFamily,
    val bodyFont: FontFamily,
    // Copy
    val copyToneTagline: String
) {
    /** Solid-fill convenience for vibes whose "gradient" is a single color. */
    val buttonBrush: Brush
        get() = if (buttonGradient.size == 1)
            Brush.linearGradient(listOf(buttonGradient[0], buttonGradient[0]))
        else Brush.linearGradient(buttonGradient)

    /** On-button text/icon color that contrasts with the button fill. */
    val onButton: Color
        get() = if (vibe == AppVibe.GrindMode) background else Color(0xFFFFFFFF)
}

private fun hex(value: Long) = Color(value)

// ── 🔥 Gen Z ────────────────────────────────────────────────────────────
val GenZTheme = VibeTheme(
    vibe = AppVibe.GenZ,
    label = "Gen Z",
    emoji = "🔥",
    background = hex(0xFF0A0812),
    surface1 = hex(0xFF130F1E),
    surface2 = hex(0xFF1C1628),
    borderColor = hex(0xFF2A1F40),
    primary = hex(0xFFA855F7),
    secondary = hex(0xFFEC4899),
    accent = hex(0xFF06B6D4),
    textPrimary = hex(0xFFF0E8FF),
    textMuted = hex(0xFF7C6FA0),
    textFaint = hex(0xFF3A2E55),
    glowColor = Color(0x33A855F7), // rgba(168,85,247,0.20)
    buttonGradient = listOf(hex(0xFF6D28D9), hex(0xFFBE185D)),
    isLight = false,
    displayFont = SyneFamily,
    bodyFont = PlusJakartaFamily,
    copyToneTagline = "chaotic-good, meme-native energy"
)

// ── 🌸 Aesthetic ─────────────────────────────────────────────────────────
val AestheticTheme = VibeTheme(
    vibe = AppVibe.Aesthetic,
    label = "Aesthetic",
    emoji = "🌸",
    background = hex(0xFFF7F3EC),
    surface1 = hex(0xFFEDE8DF),
    surface2 = hex(0xFFE5DDD3),
    borderColor = hex(0xFFD4C4B0),
    primary = hex(0xFF9A7A58),
    secondary = hex(0xFFD4856A),
    accent = hex(0xFFC9A96E),
    textPrimary = hex(0xFF3A2E22),
    textMuted = hex(0xFF9A8A78),
    textFaint = hex(0xFFC8B89A),
    glowColor = Color(0x1F9A7A58), // rgba(154,122,88,0.12)
    buttonGradient = listOf(hex(0xFF3A2E22)),
    isLight = true,
    displayFont = CormorantFamily,
    bodyFont = JostFamily,
    copyToneTagline = "slow living, romanticized stillness"
)

// ── ⚡ Grind Mode ────────────────────────────────────────────────────────
val GrindModeTheme = VibeTheme(
    vibe = AppVibe.GrindMode,
    label = "Grind Mode",
    emoji = "⚡",
    background = hex(0xFF0C0A05),
    surface1 = hex(0xFF141008),
    surface2 = hex(0xFF1E1A0E),
    borderColor = hex(0xFF2A2010),
    primary = hex(0xFFF59E0B),
    secondary = hex(0xFFD97706),
    accent = hex(0xFFFCD34D),
    textPrimary = hex(0xFFFEF3C7),
    textMuted = hex(0xFF6A5A38),
    textFaint = hex(0xFF3A3020),
    glowColor = Color(0x2EF59E0B), // rgba(245,158,11,0.18)
    buttonGradient = listOf(hex(0xFFD97706), hex(0xFFF59E0B)),
    isLight = false,
    displayFont = BarlowCondensedFamily,
    bodyFont = BarlowFamily,
    copyToneTagline = "military, no excuses, law is law"
)

// ── 🧭 Professional ──────────────────────────────────────────────────────
val ProfessionalTheme = VibeTheme(
    vibe = AppVibe.Professional,
    label = "Professional",
    emoji = "🧭",
    background = hex(0xFF141414),
    surface1 = hex(0xFF1C1C1C),
    surface2 = hex(0xFF242424),
    borderColor = hex(0xFF2A2A2A),
    primary = hex(0xFF4A7C59),
    secondary = hex(0xFF8FBC9A),
    accent = hex(0xFFC4813A),
    textPrimary = hex(0xFFF8F7F4),
    textMuted = hex(0xFF888888),
    textFaint = hex(0xFF333333),
    glowColor = Color(0x1F4A7C59), // rgba(74,124,89,0.12)
    buttonGradient = listOf(hex(0xFF4A7C59)),
    isLight = false,
    displayFont = PlayfairFamily,
    bodyFont = DMSansFamily,
    copyToneTagline = "clean, calm, neutral, complete sentences"
)

fun themeFor(vibe: AppVibe): VibeTheme = when (vibe) {
    AppVibe.GenZ -> GenZTheme
    AppVibe.Aesthetic -> AestheticTheme
    AppVibe.GrindMode -> GrindModeTheme
    AppVibe.Professional -> ProfessionalTheme
}

/** All four, in canonical display order — used by the vibe picker. */
val AllVibeThemes: List<VibeTheme> =
    listOf(GenZTheme, AestheticTheme, GrindModeTheme, ProfessionalTheme)

/**
 * CompositionLocal carrying the active theme to every composable. Provided
 * once at the root by [MindGateTheme]; read everywhere via
 * `LocalVibeTheme.current`.
 */
val LocalVibeTheme = staticCompositionLocalOf { GenZTheme }

/** Convenience accessor mirroring the MaterialTheme.* pattern. */
val vibe: VibeTheme
    @Composable get() = LocalVibeTheme.current

/**
 * Root theme provider. Sourced from the selected [AppVibe]; background and
 * key colors animate (~600ms) so changing vibe in Settings re-skins the
 * whole app smoothly (CLAUDE.md architecture rule #2).
 */
@Composable
fun MindGateTheme(
    vibe: AppVibe,
    content: @Composable () -> Unit
) {
    val target = themeFor(vibe)

    val bg by animateColor(target.background)
    val s1 by animateColor(target.surface1)
    val s2 by animateColor(target.surface2)
    val txt by animateColor(target.textPrimary)
    val prim by animateColor(target.primary)

    val animated = target.copy(
        background = bg,
        surface1 = s1,
        surface2 = s2,
        textPrimary = txt,
        primary = prim
    )

    CompositionLocalProvider(LocalVibeTheme provides animated, content = content)
}

@Composable
private fun animateColor(target: Color): State<Color> =
    animateColorAsState(targetValue = target, animationSpec = tween(600), label = "vibeColor")
