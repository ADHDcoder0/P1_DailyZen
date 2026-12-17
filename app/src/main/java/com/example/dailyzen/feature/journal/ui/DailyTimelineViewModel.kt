package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.DailyTimelineItem
import com.example.dailyzen.domain.model.TimelineItemKind
import com.example.dailyzen.domain.usecase.GetDailyTimelineUseCase
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DailyTimelineViewModel internal constructor(
    private val getDailyTimelineUseCase: GetDailyTimelineUseCase,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        getDailyTimelineUseCase: GetDailyTimelineUseCase,
    ) : this(
        getDailyTimelineUseCase = getDailyTimelineUseCase,
        clockMillis = { System.currentTimeMillis() },
    )

    private data class TimelineQuery(
        val range: TimelineRange = TimelineRange.Day,
        val anchorDateKey: String,
    )

    private data class PeriodWindow(
        val startDate: String,
        val endDate: String,
        val label: String,
    )

    private val queryState = MutableStateFlow(
        TimelineQuery(
            range = TimelineRange.Day,
            anchorDateKey = LocalDateKey.fromEpochMillis(clockMillis()),
        )
    )

    val uiState: StateFlow<DailyTimelineUiState> = queryState.flatMapLatest { query ->
        val todayKey = LocalDateKey.fromEpochMillis(clockMillis())
        val window = computePeriodWindow(query.range, query.anchorDateKey, todayKey)
        getDailyTimelineUseCase(window.startDate, window.endDate).map { items ->
            DailyTimelineUiState(
                range = query.range,
                periodLabel = window.label,
                entries = items.map { it.toUiItem(query.range) },
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DailyTimelineUiState(),
    )

    fun selectRange(range: TimelineRange) {
        queryState.update { it.copy(range = range) }
    }

    fun previousPeriod() {
        queryState.update { current ->
            val shifted = when (current.range) {
                TimelineRange.Day -> LocalDateKey.plusDays(current.anchorDateKey, -1)
                TimelineRange.Week -> LocalDateKey.plusDays(current.anchorDateKey, -7)
                TimelineRange.Month -> shiftMonth(current.anchorDateKey, -1)
            }
            current.copy(anchorDateKey = shifted)
        }
    }

    fun nextPeriod() {
        queryState.update { current ->
            val shifted = when (current.range) {
                TimelineRange.Day -> LocalDateKey.plusDays(current.anchorDateKey, 1)
                TimelineRange.Week -> LocalDateKey.plusDays(current.anchorDateKey, 7)
                TimelineRange.Month -> shiftMonth(current.anchorDateKey, 1)
            }
            current.copy(anchorDateKey = shifted)
        }
    }

    private fun DailyTimelineItem.toUiItem(range: TimelineRange): TimelineEntryUiItem {
        val uiKind = when (kind) {
            TimelineItemKind.FOCUS_SESSION -> TimelineKind.Focus
            TimelineItemKind.MOOD_RECORD -> TimelineKind.Mood
            TimelineItemKind.JOURNAL_ENTRY -> TimelineKind.Journal
            TimelineItemKind.HABIT_COMPLETION -> TimelineKind.Habit
            TimelineItemKind.REFLECTION_ENTRY -> TimelineKind.Reflection
            TimelineItemKind.TODO_COMPLETION -> TimelineKind.Task
        }
        val detailText = when {
            durationMinutes != null && durationMinutes > 0 && !subtitle.isNullOrBlank() ->
                "$durationMinutes min · $subtitle"
            durationMinutes != null && durationMinutes > 0 ->
                "$durationMinutes min"
            else -> subtitle
        }
        val timeFmt = if (range == TimelineRange.Day) {
            SimpleDateFormat("h:mm a", Locale.US)
        } else {
            SimpleDateFormat("MMM d · h:mm a", Locale.US)
        }
        val uiMood = moodRating?.let { rating ->
            MoodLevel.entries.find { it.level == rating }
        }
        return TimelineEntryUiItem(
            id = stableId,
            kind = uiKind,
            title = title,
            detail = detailText,
            timeLabel = timeFmt.format(Date(timestampMillis)),
            mood = uiMood,
        )
    }

    private fun computePeriodWindow(
        range: TimelineRange,
        anchorDateKey: String,
        todayKey: String,
    ): PeriodWindow {
        return when (range) {
            TimelineRange.Day -> {
                val yesterdayKey = LocalDateKey.plusDays(todayKey, -1)
                val label = when (anchorDateKey) {
                    todayKey -> "Today"
                    yesterdayKey -> "Yesterday"
                    else -> formatDate(anchorDateKey, "EEE, MMM d")
                }
                PeriodWindow(anchorDateKey, anchorDateKey, label)
            }
            TimelineRange.Week -> {
                val isoDay = LocalDateKey.dayOfWeekIso(anchorDateKey)
                val start = LocalDateKey.plusDays(anchorDateKey, -(isoDay - 1).toLong())
                val end = LocalDateKey.plusDays(start, 6)
                val label = "${formatDate(start, "MMM d")} – ${formatDate(end, "MMM d")}"
                PeriodWindow(start, end, label)
            }
            TimelineRange.Month -> {
                val year = anchorDateKey.substring(0, 4).toInt()
                val month = anchorDateKey.substring(5, 7).toInt()
                val start = LocalDateKey.format(year, month, 1)
                val nextMonthStart = if (month == 12) {
                    LocalDateKey.format(year + 1, 1, 1)
                } else {
                    LocalDateKey.format(year, month + 1, 1)
                }
                val end = LocalDateKey.plusDays(nextMonthStart, -1)
                PeriodWindow(start, end, formatDate(start, "MMMM yyyy"))
            }
        }
    }

    private fun shiftMonth(dateKey: String, deltaMonths: Int): String {
        val year = dateKey.substring(0, 4).toInt()
        val monthIndex = dateKey.substring(5, 7).toInt() - 1 + deltaMonths
        val newYear = year + Math.floorDiv(monthIndex, 12)
        val newMonth = Math.floorMod(monthIndex, 12) + 1
        return LocalDateKey.format(newYear, newMonth, 1)
    }

    private fun formatDate(dateKey: String, pattern: String): String {
        val millis = LocalDateKey.startOfDayMillis(dateKey)
        return SimpleDateFormat(pattern, Locale.US).format(Date(millis))
    }
}
