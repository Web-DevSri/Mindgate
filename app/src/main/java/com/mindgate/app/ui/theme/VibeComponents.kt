package com.mindgate.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Full-screen background filled with the active vibe's [VibeTheme.background].
 * Use as the root container of every screen so re-skinning is consistent.
 */
@Composable
fun VibeBackground(
    modifier: Modifier = Modifier,
    content: @Composable (VibeTheme) -> Unit
) {
    val theme = LocalVibeTheme.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        content(theme)
    }
}

/** Primary action button using the vibe's gradient/solid fill + display font. */
@Composable
fun VibePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalVibeTheme.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(theme.buttonBrush)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = theme.onButton,
            fontFamily = theme.displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 0.3.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** Secondary / outline button for "proceed anyway"-style low-emphasis actions. */
@Composable
fun VibeOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalVibeTheme.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surface1)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = theme.textMuted,
            fontFamily = theme.bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** Card surface in the vibe's surface1 color with a 1px vibe border. */
@Composable
fun VibeCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable (VibeTheme) -> Unit
) {
    val theme = LocalVibeTheme.current
    val shape = RoundedCornerShape(20.dp)
    val border = if (selected)
        BorderStroke(2.dp, theme.primary)
    else
        BorderStroke(1.dp, theme.borderColor)

    var m = modifier
        .clip(shape)
        .background(theme.surface1)
        .border(border, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)

    Box(modifier = m) { content(theme) }
}
