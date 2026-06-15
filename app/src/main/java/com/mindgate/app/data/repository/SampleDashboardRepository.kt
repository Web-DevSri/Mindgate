package com.mindgate.app.data.repository

import com.mindgate.app.domain.model.ActivityBar
import com.mindgate.app.domain.model.AppUsage
import com.mindgate.app.domain.model.DashboardData
import com.mindgate.app.domain.model.StatsPeriod
import com.mindgate.app.domain.repository.DashboardRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Placeholder analytics source. Returns realistic, deterministic sample data
 * so the dashboard UI is fully functional ahead of real tracking. Swap the
 * Hilt binding in [com.mindgate.app.di.RepositoryModule] for a Room-backed
 * implementation when AppMonitorService starts logging events.
 */
@Singleton
class SampleDashboardRepository @Inject constructor() : DashboardRepository {

    override fun getDashboardData(period: StatsPeriod): DashboardData = when (period) {
        StatsPeriod.WEEK -> week()
        StatsPeriod.MONTH -> month()
    }

    private fun week(): DashboardData {
        val activity = listOf(
            ActivityBar("M", 142, 9),
            ActivityBar("T", 98, 7),
            ActivityBar("W", 167, 12),
            ActivityBar("T", 74, 5),
            ActivityBar("F", 121, 8),
            ActivityBar("S", 188, 14),
            ActivityBar("S", 96, 6)
        )
        return DashboardData(
            period = StatsPeriod.WEEK,
            totalScreenMinutes = activity.sumOf { it.screenMinutes },
            mindfulPauses = activity.sumOf { it.pauses },
            walkedAway = 41,
            proceededAnyway = 20,
            timeReclaimedMinutes = 102,
            currentStreakDays = 5,
            activity = activity,
            topApps = listOf(
                AppUsage("Instagram", "📸", 248, 31),
                AppUsage("YouTube", "▶️", 176, 14),
                AppUsage("TikTok", "🎵", 132, 22),
                AppUsage("Reddit", "👽", 64, 9),
                AppUsage("X", "🐦", 46, 11)
            )
        )
    }

    private fun month(): DashboardData {
        val activity = listOf(
            ActivityBar("W1", 812, 58),
            ActivityBar("W2", 734, 51),
            ActivityBar("W3", 689, 47),
            ActivityBar("W4", 601, 44)
        )
        return DashboardData(
            period = StatsPeriod.MONTH,
            totalScreenMinutes = activity.sumOf { it.screenMinutes },
            mindfulPauses = activity.sumOf { it.pauses },
            walkedAway = 138,
            proceededAnyway = 62,
            timeReclaimedMinutes = 415,
            currentStreakDays = 5,
            activity = activity,
            topApps = listOf(
                AppUsage("Instagram", "📸", 1024, 132),
                AppUsage("YouTube", "▶️", 720, 61),
                AppUsage("TikTok", "🎵", 540, 88),
                AppUsage("Reddit", "👽", 268, 37),
                AppUsage("X", "🐦", 184, 44)
            )
        )
    }
}
