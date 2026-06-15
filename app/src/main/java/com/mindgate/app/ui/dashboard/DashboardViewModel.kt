package com.mindgate.app.ui.dashboard

import androidx.lifecycle.ViewModel
import com.mindgate.app.domain.model.DashboardData
import com.mindgate.app.domain.model.StatsPeriod
import com.mindgate.app.domain.repository.DashboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: DashboardRepository
) : ViewModel() {

    private val _period = MutableStateFlow(StatsPeriod.WEEK)
    val period: StateFlow<StatsPeriod> = _period.asStateFlow()

    private val _data = MutableStateFlow(repository.getDashboardData(StatsPeriod.WEEK))
    val data: StateFlow<DashboardData> = _data.asStateFlow()

    fun setPeriod(period: StatsPeriod) {
        if (period == _period.value) return
        _period.value = period
        _data.value = repository.getDashboardData(period)
    }
}
