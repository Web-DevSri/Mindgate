package com.mindgate.app.domain.model

/** Which window the dashboard analytics cover. */
enum class StatsPeriod(val label: String) {
    WEEK("This Week"),
    MONTH("This Month")
}

/** One bar in the activity chart (a day for WEEK, a week for MONTH). */
data class ActivityBar(
    val label: String,
    val screenMinutes: Int,
    val pauses: Int
)

/** Per-app usage breakdown row. */
data class AppUsage(
    val appName: String,
    val emoji: String,
    val minutes: Int,
    val opens: Int
)

/**
 * Everything the dashboard renders for a given [period]. Populated from sample
 * data today; will be sourced from Room (WalkAwayEventEntity + UsageStats) once
 * AppMonitorService is implemented.
 */
data class DashboardData(
    val period: StatsPeriod,
    val totalScreenMinutes: Int,
    val mindfulPauses: Int,
    val walkedAway: Int,
    val proceededAnyway: Int,
    val timeReclaimedMinutes: Int,
    val currentStreakDays: Int,
    val activity: List<ActivityBar>,
    val topApps: List<AppUsage>
) {
    /** Share of pauses that ended in walking away (0f..1f). */
    val walkAwayRate: Float
        get() = if (mindfulPauses == 0) 0f else walkedAway.toFloat() / mindfulPauses
}

/** Formats a minute count as e.g. "1h 42m" / "48m". */
fun formatMinutes(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}
