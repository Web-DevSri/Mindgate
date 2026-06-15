package com.mindgate.app.ui.theme

/**
 * The four selectable "vibes" that re-skin the entire app — colors, fonts,
 * copy tone and content. The [key] is the canonical value persisted to
 * DataStore (see CLAUDE.md design tokens — this is the source of truth).
 */
enum class AppVibe(val key: String) {
    GenZ("genz"),
    Aesthetic("aesthetic"),
    GrindMode("grind"),
    Professional("professional");

    companion object {
        /** Default vibe used before the user has chosen one in onboarding. */
        val DEFAULT = GenZ

        fun fromKey(key: String?): AppVibe =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
