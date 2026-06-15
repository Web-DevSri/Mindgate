# MindGate — Project Context

MindGate is a digital wellbeing Android app that acts as an "emotional
coach" rather than a strict app blocker. It uses mindful friction
(breathing pauses, personal goal reminders, soul vault content, and
vibe-matched memes) to interrupt dopamine loops on distracting apps.

This file is read automatically at the start of every Claude Code
session. Keep it up to date — especially the design tokens below —
so theme/copy values never drift across sessions.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Clean Architecture (data / domain / ui layers)
- **Async**: Kotlin Coroutines + StateFlow
- **Local DB**: Room
- **Preferences**: DataStore Preferences
- **DI**: Hilt
- **minSdk**: 26 (overlay APIs need 26+; blur effects need 31+)

---

## Project Structure

```
app/src/main/
 ├── data/
 │    ├── local/
 │    │    ├── db/          ← Room database + DAOs
 │    │    ├── datastore/    ← DataStore preferences
 │    │    └── entity/        ← Room entities
 │    └── repository/         ← Repository implementations
 ├── domain/
 │    ├── model/              ← Pure Kotlin data classes
 │    ├── repository/         ← Repository interfaces
 │    └── usecase/             ← One class per use case
 ├── ui/
 │    ├── theme/               ← VibeTheme system
 │    ├── onboarding/          ← 6-step onboarding flow
 │    ├── dashboard/           ← Home screen + analytics
 │    ├── overlay/              ← SYSTEM_ALERT_WINDOW composables
 │    └── settings/             ← Settings screen
 └── service/                   ← Background monitor + timer service
```

---

## The Vibe System (CRITICAL — read before any UI work)

The entire app has 4 selectable "vibes" that change theme colors,
fonts, copy tone, and content (memes vs quotes vs verdicts). The vibe
is chosen once during onboarding Step 0 and can be changed anytime
from Settings. **Always check `ui/theme/VibeThemes.kt` for the
current source of truth before writing or modifying any UI code.**

When in doubt, the values below are canonical:

### 🔥 Gen Z (`AppVibe.GenZ`, DataStore key `"genz"`)
| Token | Value |
|---|---|
| background | `#0A0812` |
| surface1 | `#130F1E` |
| surface2 | `#1C1628` |
| borderColor | `#2A1F40` |
| primary | `#A855F7` |
| secondary | `#EC4899` |
| accent | `#06B6D4` |
| textPrimary | `#F0E8FF` |
| textMuted | `#7C6FA0` |
| textFaint | `#3A2E55` |
| glowColor | `rgba(168,85,247,0.20)` |
| buttonGradient | `[#6D28D9, #BE185D]` |
| displayFont | Syne (weight 700–800) |
| bodyFont | Plus Jakarta Sans |
| copyTone | chaotic-good, meme-native, "bestie / no cap / fr fr" |

### 🌸 Aesthetic (`AppVibe.Aesthetic`, DataStore key `"aesthetic"`)
| Token | Value |
|---|---|
| background | `#F7F3EC` (light — only light-mode vibe) |
| surface1 | `#EDE8DF` |
| surface2 | `#E5DDD3` |
| borderColor | `#D4C4B0` |
| primary | `#9A7A58` |
| secondary | `#D4856A` |
| accent | `#C9A96E` |
| textPrimary | `#3A2E22` |
| textMuted | `#9A8A78` |
| textFaint | `#C8B89A` |
| glowColor | `rgba(154,122,88,0.12)` |
| buttonGradient | solid `#3A2E22` (dark on light) |
| displayFont | Cormorant Garamond (italic, weight 300) |
| bodyFont | Jost (weight 300–500) |
| copyTone | slow living, romanticized, journal-like, present-tense |

### ⚡ Grind Mode (`AppVibe.GrindMode`, DataStore key `"grind"`)
| Token | Value |
|---|---|
| background | `#0C0A05` |
| surface1 | `#141008` |
| surface2 | `#1E1A0E` |
| borderColor | `#2A2010` |
| primary | `#F59E0B` |
| secondary | `#D97706` |
| accent | `#FCD34D` |
| textPrimary | `#FEF3C7` |
| textMuted | `#6A5A38` |
| textFaint | `#3A3020` |
| glowColor | `rgba(245,158,11,0.18)` |
| buttonGradient | `[#D97706, #F59E0B]` |
| displayFont | Barlow Condensed (weight 700) |
| bodyFont | Barlow (weight 400–600) |
| copyTone | military, ALL CAPS for key phrases, no excuses |

**Grind Mode special rule**: NO extend/proceed options on the
Time-Up overlay. One button only. When the timer hits zero, the app
closes — no negotiation, no extension picker.

### 🧭 Professional (`AppVibe.Professional`, DataStore key `"professional"`)
| Token | Value |
|---|---|
| background | `#141414` |
| surface1 | `#1C1C1C` |
| surface2 | `#242424` |
| borderColor | `#2A2A2A` |
| primary | `#4A7C59` |
| secondary | `#8FBC9A` |
| accent | `#C4813A` |
| textPrimary | `#F8F7F4` |
| textMuted | `#888888` |
| textFaint | `#333333` |
| glowColor | `rgba(74,124,89,0.12)` |
| buttonGradient | solid `#4A7C59` |
| displayFont | Playfair Display (weight 500–600) |
| bodyFont | DM Sans (weight 300–600) |
| copyTone | clean, calm, neutral, non-judgmental, complete sentences |

---

## Core Architecture Rules

1. **Never hardcode vibe colors/fonts inline.** Always read from
   `LocalVibeTheme.current` (CompositionLocal). The active theme is
   provided by `MindGateTheme` at the root, sourced from
   `VibeThemeViewModel` which reads `selected_vibe` from DataStore.

2. **Vibe changes must re-skin instantly.** Changing vibe in Settings
   updates DataStore → `VibeThemeViewModel` StateFlow emits → entire
   app recomposes with new colors/fonts/copy. Animate background
   color transitions with `animateColorAsState` (~600ms).

3. **Copy text is vibe-dependent, not just colors.** Every screen
   that shows user-facing strings (onboarding steps, overlay nudges,
   why-reasons, button labels, empty states) needs a per-vibe copy
   map. Don't write a single hardcoded string for these — check the
   `vibeConfig` pattern established in onboarding.

4. **The Soul Vault is optional everywhere.** `soul_quote`,
   `soul_dream`, `soul_why`, and `soul_music_uri` are all nullable.
   If `SoulVaultState.isAnyFieldFilled == false`, the Soul Vault
   Banner must not render at all — fall back to the vibe-specific
   nudge/meme/verdict card instead. Never show placeholder text for
   empty vault fields.

5. **Non-judgmental copy, always.** Even in Grind Mode, the app never
   says "you failed" or "you wasted time" — it states facts ("Time
   lost today: 2h 14m") and lets the user's own goals do the emotional
   work. Grind Mode is *firm*, not *cruel*.

---

## Data Model Quick Reference

- `BlockedAppEntity` — user-selected apps to monitor (Room)
- `WalkAwayEventEntity` — every interception outcome (closed /
  proceeded / auto-closed), feeds all dashboard analytics
- `MemeReactionEntity` — react taps on Gen Z memes, feeds future
  meme curation
- `UserPreferences` (DataStore) — vibe, onboarding state, role,
  short/long-term goals, soul vault fields, avatar display mode

`AvatarDisplayMode` enum: `FULL` | `PEEKING` | `HIDDEN` — controls
how the floating timer bubble (Toby) renders over apps.

---

## Permissions This App Needs

- `PACKAGE_USAGE_STATS` — must be granted via Settings (not a runtime
  dialog) — use `PermissionHelper.openUsageStatsSettings()`
- `SYSTEM_ALERT_WINDOW` — also Settings-only — use
  `PermissionHelper.openOverlaySettings()`
- `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` — for
  `AppMonitorService` and `TimerService`
- `READ_MEDIA_AUDIO` — for the focus anthem picker

Both Settings-only permissions should be checked on every
`onResume()` of `MainActivity` and show a vibe-appropriate
`PermissionRationaleDialog` if missing.

---

## Build & Test Workflow

After implementing each major section, run:

```bash
./gradlew assembleDebug
```

Fix any compile errors before moving to the next section. Commit to
git after each section is verified working — this keeps context
windows manageable and gives clean rollback points.

**Test on a real device, not just the emulator**, once
`AppMonitorService` and the overlay system are implemented —
`UsageStatsManager` and `SYSTEM_ALERT_WINDOW` behave inconsistently
on emulators.

---

## Implementation Order (recommended)

1. Project setup, Gradle deps, manifest permissions
2. Vibe theme system (`ui/theme/`)
3. Onboarding flow (6 steps, vibe-aware)
4. Data layer (Room, DataStore, repositories)
5. Background monitor service — **test on real device here**
6. Interception overlay UI (meme/journal/verdict/soul-vault cards)
7. Dashboard & analytics
8. Settings screen
9. Meme content + Soul Vault integration
10. Navigation & final wiring

---

## Things to Double-Check Before Marking a Feature "Done"

- [ ] No hardcoded hex colors or font names outside `VibeThemes.kt`
- [ ] All user-facing strings have entries for all 4 vibes
- [ ] Soul Vault banner gracefully hides when vault is empty
- [ ] Grind Mode has no extend/proceed button on Time-Up overlay
- [ ] Countdown disables interaction until it completes (5s)
- [ ] Events are logged to Room and reflected on the dashboard
- [ ] Avatar bubble respects `AvatarDisplayMode` setting
- [ ] Background/text colors animate smoothly on vibe change
