package com.example.dailyzen.feature.analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.repository.MoodRecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MoodTrendsViewModel internal constructor(
    private val moodRecordRepository: MoodRecordRepository,
    clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        moodRecordRepository: MoodRecordRepository,
    ) : this(
        moodRecordRepository = moodRecordRepository,
        clockMillis = { System.currentTimeMillis() },
    )

    private val currentCalendarYear: Int = Calendar.getInstance()
        .apply { timeInMillis = clockMillis() }
        .get(Calendar.YEAR)

    private val selectedYear = MutableStateFlow(currentCalendarYear)

    val uiState: StateFlow<MoodTrendsUiState> = selectedYear.flatMapLatest { year ->
        val startDate = "${year - 1}-01-01"
        val endDate = "$year-12-31"
        moodRecordRepository.observeRecordsInRange(startDate, endDate).map { records ->
            val currentPrefix = "$year-"
            val prevPrefix = "${year - 1}-"
            val currentRecords = records.filter { it.date.startsWith(currentPrefix) }
            val prevRecords = records.filter { it.date.startsWith(prevPrefix) }

            val avgMood = if (currentRecords.isEmpty()) {
                null
            } else {
                currentRecords.map { it.rating }.average().toFloat()
            }
            val prevAvg = if (prevRecords.isEmpty()) {
                null
            } else {
                prevRecords.map { it.rating }.average().toFloat()
            }
            val deltaLabel = if (avgMood != null && prevAvg != null) {
                val delta = avgMood - prevAvg
                if (abs(delta) < 0.05f) {
                    "Same as ${year - 1}"
                } else {
                    String.format(Locale.US, "%+.1f vs %d", delta, year - 1)
                }
            } else {
                null
            }

            val monthlyAverages = (1..12).map { month ->
                val monthPrefix = String.format(Locale.US, "%04d-%02d-", year, month)
                val monthRecords = currentRecords.filter { it.date.startsWith(monthPrefix) }
                if (monthRecords.isEmpty()) null else monthRecords.map { it.rating }.average().toFloat()
            }

            MoodTrendsUiState(
                year = year,
                averageMood = avgMood,
                previousDeltaLabel = deltaLabel,
                monthlyAverages = monthlyAverages,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MoodTrendsUiState(year = currentCalendarYear),
    )

    fun previousYear() {
        selectedYear.update { it - 1 }
    }

    fun nextYear() {
        selectedYear.update { it + 1 }
    }
}
