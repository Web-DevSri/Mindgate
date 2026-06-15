package com.mindgate.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.mindgate.app.domain.model.ActivityBar
import com.mindgate.app.domain.model.AppUsage
import com.mindgate.app.domain.model.DashboardData
import com.mindgate.app.domain.model.StatsPeriod
import com.mindgate.app.domain.model.formatMinutes
import com.mindgate.app.ui.theme.AllVibeThemes
import com.mindgate.app.ui.theme.AppVibe
import com.mindgate.app.ui.theme.LocalVibeTheme
import com.mindgate.app.ui.theme.VibeCard
import com.mindgate.app.ui.theme.VibeTheme

/**
 * Home / analytics dashboard. Fully vibe-driven — every color and font comes
 * from [LocalVibeTheme]. Shows progress + app-usage metadata over a Week or
 * Month window, and lets the user share a branded summary card as an image.
 */
@Composable
fun DashboardScreen(
    currentVibe: AppVibe,
    onSelectVibe: (AppVibe) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val theme = LocalVibeTheme.current
    val context = LocalContext.current
    val period by viewModel.period.collectAsStateWithLifecycle()
    val data by viewModel.data.collectAsStateWithLifecycle()

    val captureController = rememberCaptureController()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 52.dp, bottom = 40.dp)
        ) {
            DashboardHeader(
                onShare = { captureController.toBitmap()?.let { shareBitmap(context, it) } }
            )

            Spacer(Modifier.height(20.dp))

            PeriodToggle(selected = period, onSelect = viewModel::setPeriod)

            Spacer(Modifier.height(20.dp))

            // Shareable branded summary (this is what gets exported to image)
            ShareableSummaryCard(
                data = data,
                modifier = Modifier
                    .fillMaxWidth()
                    .capturable(captureController)
            )

            Spacer(Modifier.height(24.dp))

            SectionLabel(if (period == StatsPeriod.WEEK) "Daily activity" else "Weekly activity")
            Spacer(Modifier.height(12.dp))
            ActivityChart(bars = data.activity)

            Spacer(Modifier.height(24.dp))

            SectionLabel("At a glance")
            Spacer(Modifier.height(12.dp))
            StatGrid(data)

            Spacer(Modifier.height(24.dp))

            SectionLabel("Where your time went")
            Spacer(Modifier.height(12.dp))
            AppUsageList(data.topApps)

            Spacer(Modifier.height(28.dp))

            SectionLabel("Appearance")
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AllVibeThemes.forEach { v ->
                    VibeSwitchRow(
                        option = v,
                        selected = v.vibe == currentVibe,
                        onClick = { onSelectVibe(v.vibe) }
                    )
                }
            }
        }
    }
}

// ── Header ───────────────────────────────────────────────────────────────
@Composable
private fun DashboardHeader(onShare: () -> Unit) {
    val theme = LocalVibeTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "MINDGATE",
                color = theme.textMuted,
                fontFamily = theme.bodyFont,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
            Text(
                text = "Your progress",
                color = theme.textPrimary,
                fontFamily = theme.displayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp
            )
        }
        // Share button
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(theme.surface1)
                .border(1.dp, theme.borderColor, RoundedCornerShape(14.dp))
                .clickable(onClick = onShare)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("↗", color = theme.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Text(
                "Share",
                color = theme.textPrimary,
                fontFamily = theme.bodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}

// ── Period toggle ──────────────────────────────────────────────────────────
@Composable
private fun PeriodToggle(selected: StatsPeriod, onSelect: (StatsPeriod) -> Unit) {
    val theme = LocalVibeTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(theme.surface1)
            .border(1.dp, theme.borderColor, RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        StatsPeriod.entries.forEach { p ->
            val on = p == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (on) theme.primary else Color.Transparent)
                    .clickable { onSelect(p) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = p.label,
                    color = if (on) theme.onButton else theme.textMuted,
                    fontFamily = theme.bodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ── Shareable summary card ───────────────────────────────────────────────
@Composable
private fun ShareableSummaryCard(data: DashboardData, modifier: Modifier = Modifier) {
    val theme = LocalVibeTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(theme.surface1)
            .border(1.dp, theme.borderColor, RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(theme.glowColor),
                contentAlignment = Alignment.Center
            ) { Text("✦", color = theme.primary, fontSize = 15.sp) }
            Spacer(Modifier.width(8.dp))
            Text(
                "MindGate · ${data.period.label}",
                color = theme.textMuted,
                fontFamily = theme.bodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Time reclaimed",
            color = theme.textMuted,
            fontFamily = theme.bodyFont,
            fontSize = 13.sp
        )
        Text(
            formatMinutes(data.timeReclaimedMinutes),
            color = theme.primary,
            fontFamily = theme.displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 46.sp
        )

        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            MiniStat("Walked away", "${data.walkedAway}×", theme.accent)
            MiniStat("Mindful pauses", "${data.mindfulPauses}", theme.secondary)
            MiniStat("Streak", "${data.currentStreakDays}d", theme.primary)
        }

        Spacer(Modifier.height(18.dp))
        MiniBars(data.activity)
    }
}

@Composable
private fun MiniStat(label: String, value: String, accent: Color) {
    val theme = LocalVibeTheme.current
    Column {
        Text(
            value,
            color = accent,
            fontFamily = theme.displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )
        Text(label, color = theme.textMuted, fontFamily = theme.bodyFont, fontSize = 11.sp)
    }
}

/** Compact bar strip used inside the shareable card. */
@Composable
private fun MiniBars(bars: List<ActivityBar>) {
    val theme = LocalVibeTheme.current
    val max = (bars.maxOfOrNull { it.screenMinutes } ?: 1).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val frac = bar.screenMinutes.toFloat() / max
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(frac.coerceIn(0.08f, 1f))
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.verticalGradient(listOf(theme.primary, theme.secondary))
                    )
            )
        }
    }
}

// ── Full activity chart ──────────────────────────────────────────────────
@Composable
private fun ActivityChart(bars: List<ActivityBar>) {
    val theme = LocalVibeTheme.current
    val max = (bars.maxOfOrNull { it.screenMinutes } ?: 1).coerceAtLeast(1)
    VibeCard(modifier = Modifier.fillMaxWidth()) { t ->
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                bars.forEach { bar ->
                    val frac = (bar.screenMinutes.toFloat() / max).coerceIn(0.05f, 1f)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            formatMinutes(bar.screenMinutes),
                            color = t.textFaint,
                            fontFamily = t.bodyFont,
                            fontSize = 9.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    Brush.verticalGradient(listOf(t.primary, t.secondary))
                                )
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                bars.forEach { bar ->
                    Text(
                        bar.label,
                        modifier = Modifier.weight(1f),
                        color = t.textMuted,
                        fontFamily = t.bodyFont,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

// ── Stat grid ──────────────────────────────────────────────────────────────
@Composable
private fun StatGrid(data: DashboardData) {
    val theme = LocalVibeTheme.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Modifier.weight(1f), "Total screen time", formatMinutes(data.totalScreenMinutes), data.period.label.lowercase(), theme.secondary)
            StatCard(Modifier.weight(1f), "Mindful pauses", "${data.mindfulPauses}", "interruptions", theme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Modifier.weight(1f), "Walked away", "${(data.walkAwayRate * 100).toInt()}%", "${data.walkedAway} of ${data.mindfulPauses}", theme.accent)
            StatCard(Modifier.weight(1f), "Current streak", "${data.currentStreakDays}", "days strong", theme.primary)
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier,
    label: String,
    big: String,
    sub: String,
    accent: Color
) {
    val theme = LocalVibeTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surface1)
            .border(1.dp, theme.borderColor, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(label, color = theme.textMuted, fontFamily = theme.bodyFont, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Text(big, color = accent, fontFamily = theme.displayFont, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        Text(sub, color = theme.textFaint, fontFamily = theme.bodyFont, fontSize = 11.sp)
    }
}

// ── Per-app usage ───────────────────────────────────────────────────────────
@Composable
private fun AppUsageList(apps: List<AppUsage>) {
    val theme = LocalVibeTheme.current
    val max = (apps.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)
    VibeCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            apps.forEach { app ->
                AppUsageRow(app, max)
            }
        }
    }
}

@Composable
private fun AppUsageRow(app: AppUsage, maxMinutes: Int) {
    val theme = LocalVibeTheme.current
    val frac = (app.minutes.toFloat() / maxMinutes).coerceIn(0.04f, 1f)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(app.emoji, fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                app.appName,
                modifier = Modifier.weight(1f),
                color = theme.textPrimary,
                fontFamily = theme.bodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                formatMinutes(app.minutes),
                color = theme.textPrimary,
                fontFamily = theme.displayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "· ${app.opens} opens",
                color = theme.textMuted,
                fontFamily = theme.bodyFont,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        // Usage bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(theme.surface2)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.horizontalGradient(listOf(theme.primary, theme.secondary)))
            )
        }
    }
}

// ── Shared bits ──────────────────────────────────────────────────────────
@Composable
private fun SectionLabel(text: String) {
    val theme = LocalVibeTheme.current
    Text(
        text = text,
        color = theme.textMuted,
        fontFamily = theme.bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun VibeSwitchRow(
    option: VibeTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalVibeTheme.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) theme.surface2 else theme.surface1)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) theme.primary else theme.borderColor,
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(option.emoji, fontSize = 18.sp)
        Spacer(Modifier.size(12.dp))
        Text(
            text = option.label,
            color = theme.textPrimary,
            fontFamily = theme.bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(option.primary, option.secondary, option.accent).forEach { c ->
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(c)
                )
            }
        }
        if (selected) {
            Spacer(Modifier.size(12.dp))
            Text("✓", color = theme.primary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}
