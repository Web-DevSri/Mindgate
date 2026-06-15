package com.mindgate.app.domain.repository

import com.mindgate.app.domain.model.DashboardData
import com.mindgate.app.domain.model.StatsPeriod

/**
 * Supplies analytics for the dashboard. The current implementation returns
 * sample data; a Room-backed implementation will replace it once the monitor
 * service logs real WalkAwayEvents and usage stats.
 */
interface DashboardRepository {
    fun getDashboardData(period: StatsPeriod): DashboardData
}
