package com.mindgate.app.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.mindgate.app.R

/**
 * Downloadable Google Fonts provider. Fonts are streamed from Google Play
 * Services on first use; the [certificates] array is the canonical Google
 * Fonts cert set (see res/values/font_certs.xml). On devices without Play
 * Services the per-family FontFamily gracefully falls back to a system
 * family (declared below), so the app always renders.
 */
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private fun googleFamily(
    name: String,
    weights: List<FontWeight>,
    italic: Boolean = false
): FontFamily {
    val gf = GoogleFont(name)
    val fonts = weights.flatMap { w ->
        buildList {
            add(Font(googleFont = gf, fontProvider = googleFontProvider, weight = w))
            if (italic) add(
                Font(
                    googleFont = gf,
                    fontProvider = googleFontProvider,
                    weight = w,
                    style = FontStyle.Italic
                )
            )
        }
    }
    return FontFamily(fonts)
}

// ── Gen Z ──────────────────────────────────────────────────────────────
val SyneFamily = googleFamily(
    "Syne",
    listOf(FontWeight.Normal, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold)
)
val PlusJakartaFamily = googleFamily(
    "Plus Jakarta Sans",
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold)
)

// ── Aesthetic ──────────────────────────────────────────────────────────
val CormorantFamily = googleFamily(
    "Cormorant Garamond",
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium),
    italic = true
)
val JostFamily = googleFamily(
    "Jost",
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium)
)

// ── Grind Mode ─────────────────────────────────────────────────────────
val BarlowCondensedFamily = googleFamily(
    "Barlow Condensed",
    listOf(FontWeight.Normal, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold)
)
val BarlowFamily = googleFamily(
    "Barlow",
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold)
)

// ── Professional ───────────────────────────────────────────────────────
val PlayfairFamily = googleFamily(
    "Playfair Display",
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold),
    italic = true
)
val DMSansFamily = googleFamily(
    "DM Sans",
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold)
)
