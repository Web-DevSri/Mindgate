package com.mindgate.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindgate.app.ui.theme.AllVibeThemes
import com.mindgate.app.ui.theme.AppVibe
import com.mindgate.app.ui.theme.LocalVibeTheme
import com.mindgate.app.ui.theme.VibeCard
import com.mindgate.app.ui.theme.VibePrimaryButton
import com.mindgate.app.ui.theme.VibeTheme

/**
 * Onboarding Step 0 — vibe selection. Tapping a card persists the choice and
 * re-skins this very screen instantly (a live preview of what the user is
 * picking). Confirming completes onboarding.
 */
@Composable
fun VibeSelectionScreen(
    currentVibe: AppVibe,
    onVibeTapped: (AppVibe) -> Unit,
    onConfirm: (AppVibe) -> Unit
) {
    val theme = LocalVibeTheme.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .padding(horizontal = 24.dp)
            .padding(top = 56.dp, bottom = 24.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            Text(
                text = "Choose your vibe",
                color = theme.textPrimary,
                fontFamily = theme.displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "This sets the whole app — colors, tone, and how MindGate talks to you. Change it anytime in Settings.",
                color = theme.textMuted,
                fontFamily = theme.bodyFont,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AllVibeThemes, key = { it.vibe.key }) { vibeTheme ->
                    VibeOptionCard(
                        option = vibeTheme,
                        selected = vibeTheme.vibe == currentVibe,
                        onClick = { onVibeTapped(vibeTheme.vibe) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            VibePrimaryButton(
                text = "Continue with ${theme.label}",
                onClick = { onConfirm(currentVibe) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun VibeOptionCard(
    option: VibeTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val active = LocalVibeTheme.current
    VibeCard(
        modifier = Modifier.fillMaxWidth(),
        selected = selected,
        onClick = onClick
    ) { _ ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = option.emoji, fontSize = 26.sp)
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = option.label,
                    color = active.textPrimary,
                    fontFamily = active.displayFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = option.copyToneTagline,
                    color = active.textMuted,
                    fontFamily = active.bodyFont,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(10.dp))
                // Swatch row previewing this vibe's palette
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        option.background,
                        option.primary,
                        option.secondary,
                        option.accent
                    ).forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(c)
                        )
                    }
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(active.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", color = active.onButton, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
