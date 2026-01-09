package com.matgrit.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matgrit.data.database.TestSessionDao
import com.matgrit.data.repository.TestSessionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProgressUiState(
    val timeRange: TimeRange = TimeRange.SEVEN_DAYS,
    val viewMode: ViewMode = ViewMode.BEST,
    val currentIntos: Float = 0f,
    val bestIntos: Float = 0f,
    val dailyStats: List<TestSessionDao.DailyStat> = emptyList(),
    val testCount: Int = 0
)

enum class TimeRange(val days: Int, val label: String) {
    TODAY(1, "Today"),
    SEVEN_DAYS(7, "7 Days"),
    THIRTY_DAYS(30, "30 Days"),
    ALL_TIME(0, "All Time") // 0 = all time
}

enum class ViewMode(val label: String) {
    BEST("Best"),
    AVERAGE("Average")
}

class ProgressViewModel(
    private val repository: TestSessionRepository
) : ViewModel() {

    private val _timeRange = MutableStateFlow(TimeRange.SEVEN_DAYS)
    private val _viewMode = MutableStateFlow(ViewMode.BEST)

    val uiState: StateFlow<ProgressUiState> = combine(
        _timeRange,
        _viewMode
    ) { timeRange, viewMode ->
        Pair(timeRange, viewMode)
    }.flatMapLatest { (timeRange, viewMode) ->
        loadProgressData(timeRange, viewMode)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressUiState()
    )

    init {
        // Load initial data
        viewModelScope.launch {
            repository.getCurrentIntos()
        }
    }

    fun setTimeRange(timeRange: TimeRange) {
        _timeRange.value = timeRange
    }

    fun setViewMode(viewMode: ViewMode) {
        _viewMode.value = viewMode
    }

    private fun loadProgressData(
        timeRange: TimeRange,
        viewMode: ViewMode
    ): Flow<ProgressUiState> {
        return combine(
            getStatsForTimeRange(timeRange),
            flow { emit(repository.getCurrentIntos()) },
            flow { emit(repository.getAllTimeBest()) },
            flow { emit(repository.getTestCount()) }
        ) { stats, current, best, count ->
            ProgressUiState(
                timeRange = timeRange,
                viewMode = viewMode,
                currentIntos = current,
                bestIntos = best,
                dailyStats = stats,
                testCount = count
            )
        }
    }

    private fun getStatsForTimeRange(timeRange: TimeRange): Flow<List<TestSessionDao.DailyStat>> {
        return when (timeRange) {
            TimeRange.TODAY -> repository.getTodayStats()
            TimeRange.SEVEN_DAYS -> repository.getWeekStats()
            TimeRange.THIRTY_DAYS -> repository.getMonthStats()
            TimeRange.ALL_TIME -> repository.getAllTimeStats()
        }
    }
}
