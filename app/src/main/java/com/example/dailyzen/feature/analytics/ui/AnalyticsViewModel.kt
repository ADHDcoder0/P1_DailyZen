package com.example.dailyzen.feature.analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.ui.components.HeatmapCell
import com.example.dailyzen.ui.components.HeatmapMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AnalyticsViewModel internal constructor(
    private val focusSessionRepository: FocusSessionRepository,
    private val moodRecordRepository: MoodRecordRepository,
    private val habitRepository: HabitRepository,
    private val habitCompletionRepository: HabitCompletionRepository,
    private val journalEntryRepository: JournalEntryRepository,
    private val reflectionEntryRepository: ReflectionEntryRepository,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        focusSessionRepository: FocusSessionRepository,
        moodRecordRepository: MoodRecordRepository,
        habitRepository: HabitRepository,
        habitCompletionRepository: HabitCompletionRepository,
        journalEntryRepository: JournalEntryRepository,
        reflectionEntryRepository: ReflectionEntryRepository,
    ) : this(
        focusSessionRepository = focusSessionRepository,
        moodRecordRepository = moodRecordRepository,
        habitRepository = habitRepository,
        habitCompletionRepository = habitCompletionRepository,
        journalEntryRepository = journalEntryRepository,
        reflectionEntryRepository = reflectionEntryRepository,
        clockMillis = { System.currentTimeMillis() },
    )

    private data class ControlsState(
        val selectedTab: AnalyticsTab = AnalyticsTab.Overview,
        val selectedRange: AnalyticsRange = AnalyticsRange.Year,
        val year: Int,
        val heatmapMode: HeatmapMode = HeatmapMode.Focus,
        val selectedDayCellId: String? = null,
    )

    private data class YearRecords(
        val sessions: List<FocusSession>,
        val moods: List<MoodRecord>,
        val habits: List<Habit>,
        val completions: List<HabitCompletion>,
        val journals: List<JournalEntry>,
        val reflections: List<ReflectionEntry>,
    )

    private val currentCalendarYear: Int = Calendar.getInstance()
        .apply { timeInMillis = clockMillis() }
        .get(Calendar.YEAR)

    private val controls = MutableStateFlow(ControlsState(year = currentCalendarYear))

    private val yearFlow = controls
        .flatMapLatest { ctrl ->
            val start = "${ctrl.year}-01-01"
            val end = "${ctrl.year}-12-31"
            val activityA = combine(
                focusSessionRepository.observeSessionsInRange(start, end),
                moodRecordRepository.observeRecordsInRange(start, end),
                habitRepository.observeHabits(includeArchived = false),
                habitCompletionRepository.observeCompletionsInRange(start, end),
            ) { sessions, moods, habits, completions ->
                YearRecords(
                    sessions = sessions,
                    moods = moods,
                    habits = habits,
                    completions = completions,
                    journals = emptyList(),
                    reflections = emptyList(),
                )
            }
            val activityB = combine(
                journalEntryRepository.observeEntriesInRange(start, end),
                reflectionEntryRepository.observeReflectionsInRange(start, end),
            ) { journals, reflections ->
                journals to reflections
            }
            combine(activityA, activityB) { base, (journals, reflections) ->
                base.copy(journals = journals, reflections = reflections)
            }
        }

    val uiState: StateFlow<AnalyticsUiState> = combine(
        controls,
        yearFlow,
    ) { ctrl, data ->
        buildUiState(ctrl, data)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState(year = currentCalendarYear),
    )

    private fun buildUiState(
        ctrl: ControlsState,
        data: YearRecords,
    ): AnalyticsUiState {
        val now = clockMillis()
        val todayKey = LocalDateKey.fromEpochMillis(now)
        val year = ctrl.year
        val yearStart = "$year-01-01"
        val yearEnd = "$year-12-31"

        val validFocusSessions = data.sessions.filter {
            it.mode == FocusMode.FOCUS && it.status != FocusSessionStatus.CANCELLED
        }

        val (rangeStart, rangeEnd) = computeRangeBounds(
            year = year,
            range = ctrl.selectedRange,
            todayKey = todayKey,
        )

        val focusInRange = validFocusSessions.filter { it.date in rangeStart..rangeEnd }
        val focusSecondsInRange = focusInRange.sumOf { it.actualDurationSeconds }
        val focusHours = if (focusSecondsInRange > 0) focusSecondsInRange / 3600f else null
        val focusSessionsCount = focusInRange.size.takeIf { it > 0 }

        val moodsInRange = data.moods.filter { it.date in rangeStart..rangeEnd }
        val avgMood = moodsInRange
            .takeIf { it.isNotEmpty() }
            ?.map { it.rating }
            ?.average()
            ?.toFloat()

        val journalsInRangeCount = data.journals.count { it.date in rangeStart..rangeEnd }
            .takeIf { it > 0 }

        val completionsInRange = data.completions.filter { it.date in rangeStart..rangeEnd }
        val reflectionsInRange = data.reflections.filter { it.date in rangeStart..rangeEnd }

        val activeDatesInRange = buildSet {
            focusInRange.forEach { add(it.date) }
            moodsInRange.forEach { add(it.date) }
            completionsInRange.forEach { add(it.date) }
            data.journals.filter { it.date in rangeStart..rangeEnd }.forEach { add(it.date) }
            reflectionsInRange.forEach { add(it.date) }
        }

        val habitConsistencyPct = computeHabitConsistencyPct(
            habits = data.habits,
            completions = completionsInRange,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd,
            todayKey = todayKey,
            hasAnyActivityInRange = activeDatesInRange.isNotEmpty(),
        )

        val yearActiveDates = buildSet {
            validFocusSessions.forEach { add(it.date) }
            data.moods.forEach { add(it.date) }
            data.completions.forEach { add(it.date) }
            data.journals.forEach { add(it.date) }
            data.reflections.forEach { add(it.date) }
        }

        val heatmapCells = buildHeatmapCells(
            year = year,
            mode = ctrl.heatmapMode,
            focusSessions = validFocusSessions,
            moods = data.moods,
            habits = data.habits,
            completions = data.completions,
            journals = data.journals,
            reflections = data.reflections,
        )
        val selectedDayCell = ctrl.selectedDayCellId?.let { id ->
            heatmapCells.find { it.id == id }
        }

        val monthlyFocusHours = (1..12).map { month ->
            val prefix = String.format(Locale.US, "%04d-%02d-", year, month)
            validFocusSessions
                .filter { it.date.startsWith(prefix) }
                .sumOf { it.actualDurationSeconds } / 3600f
        }

        val patternNotes = if (yearActiveDates.size < MIN_PATTERN_ACTIVE_DAYS) {
            emptyList()
        } else {
            buildPatternNotes(
                year = year,
                yearActiveDays = yearActiveDates.size,
                focusSessions = validFocusSessions,
                monthlyFocusHours = monthlyFocusHours,
            )
        }

        val correlations = buildCorrelations(
            focusSessions = validFocusSessions,
            moods = data.moods,
            completions = data.completions,
        )

        val wellbeingIndicators = buildWellbeingIndicators(
            year = year,
            yearActiveDays = yearActiveDates.size,
            focusSessions = validFocusSessions,
            moods = data.moods,
            reflections = data.reflections,
        )

        return AnalyticsUiState(
            isLoading = false,
            errorMessage = null,
            selectedTab = ctrl.selectedTab,
            selectedRange = ctrl.selectedRange,
            year = year,
            focusHours = focusHours,
            avgMood = avgMood,
            habitConsistencyPct = habitConsistencyPct,
            journalEntriesCount = journalsInRangeCount,
            focusSessionsCount = focusSessionsCount,
            activeDaysCount = activeDatesInRange.size,
            yearActiveDaysCount = yearActiveDates.size,
            heatmapMode = ctrl.heatmapMode,
            heatmapCells = heatmapCells,
            selectedDayCell = selectedDayCell,
            monthlyFocusHours = monthlyFocusHours,
            patternNotes = patternNotes,
            correlations = correlations,
            wellbeingIndicators = wellbeingIndicators,
        )
    }

    private fun computeRangeBounds(
        year: Int,
        range: AnalyticsRange,
        todayKey: String,
    ): Pair<String, String> {
        val yearStart = "$year-01-01"
        val yearEnd = "$year-12-31"
        val anchor = if (todayKey.startsWith("$year-")) todayKey else yearEnd

        return when (range) {
            AnalyticsRange.Day -> anchor to anchor
            AnalyticsRange.Week -> {
                val isoDay = LocalDateKey.dayOfWeekIso(anchor)
                val rawStart = LocalDateKey.plusDays(anchor, -(isoDay - 1).toLong())
                val rawEnd = LocalDateKey.plusDays(rawStart, 6)
                maxOf(rawStart, yearStart) to minOf(rawEnd, yearEnd)
            }
            AnalyticsRange.Month -> {
                val month = anchor.substring(5, 7).toInt()
                val start = LocalDateKey.format(year, month, 1)
                val nextMonthStart = if (month == 12) {
                    LocalDateKey.format(year + 1, 1, 1)
                } else {
                    LocalDateKey.format(year, month + 1, 1)
                }
                val end = LocalDateKey.plusDays(nextMonthStart, -1)
                start to end
            }
            AnalyticsRange.Year -> yearStart to yearEnd
        }
    }

    private fun computeHabitConsistencyPct(
        habits: List<Habit>,
        completions: List<HabitCompletion>,
        rangeStart: String,
        rangeEnd: String,
        todayKey: String,
        hasAnyActivityInRange: Boolean,
    ): Int? {
        if (habits.isEmpty() || !hasAnyActivityInRange) return null
        val effectiveEnd = minOf(rangeEnd, todayKey)
        if (rangeStart > effectiveEnd) return null

        val completionPairs = completions.map { it.habitId to it.date }.toSet()
        var totalScheduled = 0
        var totalCompleted = 0

        val startEpoch = LocalDateKey.toEpochDay(rangeStart)
        val endEpoch = LocalDateKey.toEpochDay(effectiveEnd)
        for (epoch in startEpoch..endEpoch) {
            val dateKey = LocalDateKey.fromEpochDay(epoch)
            val isoDay = LocalDateKey.dayOfWeekIso(dateKey)
            habits.forEach { habit ->
                if (habit.scheduledDays.isEmpty() || isoDay in habit.scheduledDays) {
                    totalScheduled++
                    if ((habit.id to dateKey) in completionPairs) {
                        totalCompleted++
                    }
                }
            }
        }

        if (totalScheduled == 0) return null
        return ((totalCompleted * 100f) / totalScheduled).roundToInt().coerceIn(0, 100)
    }

    private fun buildHeatmapCells(
        year: Int,
        mode: HeatmapMode,
        focusSessions: List<FocusSession>,
        moods: List<MoodRecord>,
        habits: List<Habit>,
        completions: List<HabitCompletion>,
        journals: List<JournalEntry>,
        reflections: List<ReflectionEntry>,
    ): List<HeatmapCell> {
        val hasModeData = when (mode) {
            HeatmapMode.Focus -> focusSessions.isNotEmpty()
            HeatmapMode.Mood -> moods.isNotEmpty()
            HeatmapMode.Habits -> completions.isNotEmpty()
        }
        if (!hasModeData) return emptyList()

        val focusMinutesByDate = focusSessions.groupBy { it.date }.mapValues { (_, list) ->
            val secs = list.sumOf { it.actualDurationSeconds }
            if (secs > 0) ((secs + 30) / 60).coerceAtLeast(1) else 0
        }
        val focusCountByDate = focusSessions.groupingBy { it.date }.eachCount()
        val moodsByDate = moods.groupBy { it.date }
        val completionsByDate = completions.groupBy { it.date }
        val journalCountByDate = journals.groupingBy { it.date }.eachCount()
        val reflectionCountByDate = reflections.groupingBy { it.date }.eachCount()

        val jan1 = "$year-01-01"
        val dec31 = "$year-12-31"
        val startOffset = LocalDateKey.dayOfWeekIso(jan1) - 1
        val endOffset = 7 - LocalDateKey.dayOfWeekIso(dec31)
        val gridStartEpoch = LocalDateKey.toEpochDay(LocalDateKey.plusDays(jan1, -startOffset.toLong()))
        val gridEndEpoch = LocalDateKey.toEpochDay(LocalDateKey.plusDays(dec31, endOffset.toLong()))

        val labelFmt = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)

        return (gridStartEpoch..gridEndEpoch).map { epoch ->
            val dateKey = LocalDateKey.fromEpochDay(epoch)
            val inYear = dateKey.startsWith("$year-")
            val dateLabel = labelFmt.format(Date(LocalDateKey.startOfDayMillis(dateKey)))

            if (!inYear) {
                HeatmapCell(
                    id = dateKey,
                    dateLabel = dateLabel,
                    level = 0,
                    summary = "Outside $year.",
                )
            } else {
                val focusMin = focusMinutesByDate[dateKey] ?: 0
                val focusSessionsCount = focusCountByDate[dateKey] ?: 0
                val dayMoods = moodsByDate[dateKey].orEmpty()
                val dayCompletions = completionsByDate[dateKey].orEmpty()
                val dayJournals = journalCountByDate[dateKey] ?: 0
                val dayReflections = reflectionCountByDate[dateKey] ?: 0

                val level = when (mode) {
                    HeatmapMode.Focus -> when {
                        focusMin <= 0 -> 0
                        focusMin < 25 -> 1
                        focusMin < 60 -> 2
                        focusMin < 120 -> 3
                        else -> 4
                    }
                    HeatmapMode.Mood -> if (dayMoods.isEmpty()) {
                        0
                    } else {
                        dayMoods.map { it.rating }.average().roundToInt().coerceIn(1, 5)
                    }
                    HeatmapMode.Habits -> {
                        val doneCount = dayCompletions.size
                        if (doneCount == 0) {
                            0
                        } else {
                            val isoDay = LocalDateKey.dayOfWeekIso(dateKey)
                            val scheduledCount = habits.count {
                                it.scheduledDays.isEmpty() || isoDay in it.scheduledDays
                            }.coerceAtLeast(doneCount)
                            val ratio = doneCount.toFloat() / scheduledCount.toFloat()
                            when {
                                ratio <= 0.25f -> 1
                                ratio <= 0.50f -> 2
                                ratio <= 0.75f -> 3
                                else -> 4
                            }
                        }
                    }
                }

                val summaryParts = buildList {
                    if (focusMin > 0) {
                        add("$focusMin min focus ($focusSessionsCount session${if (focusSessionsCount == 1) "" else "s"})")
                    }
                    if (dayMoods.isNotEmpty()) {
                        val avg = dayMoods.map { it.rating }.average()
                        add(String.format(Locale.US, "Avg mood %.1f/5", avg))
                    }
                    if (dayCompletions.isNotEmpty()) {
                        add("${dayCompletions.size} habit${if (dayCompletions.size == 1) "" else "s"} completed")
                    }
                    if (dayJournals > 0) {
                        add("$dayJournals journal entr${if (dayJournals == 1) "y" else "ies"}")
                    }
                    if (dayReflections > 0) {
                        add("$dayReflections reflection${if (dayReflections == 1) "" else "s"}")
                    }
                }

                HeatmapCell(
                    id = dateKey,
                    dateLabel = dateLabel,
                    level = level,
                    summary = if (summaryParts.isEmpty()) "No activity logged on this day." else summaryParts.joinToString(" · "),
                )
            }
        }
    }

    private fun buildPatternNotes(
        year: Int,
        yearActiveDays: Int,
        focusSessions: List<FocusSession>,
        monthlyFocusHours: List<Float>,
    ): List<String> = buildList {
        add("Activity was recorded on $yearActiveDays days in $year.")
        if (focusSessions.isNotEmpty()) {
            val byWeekday = focusSessions.groupBy { LocalDateKey.dayOfWeekIso(it.date) }
                .mapValues { (_, list) -> list.sumOf { it.actualDurationSeconds } }
            val topWeekday = byWeekday.maxByOrNull { it.value }?.key
            if (topWeekday != null) {
                add("Higher focus minutes were observed on ${isoWeekdayFullName(topWeekday)}s.")
            }
            val peakMonthIndex = monthlyFocusHours.indices.maxByOrNull { monthlyFocusHours[it] }
            if (peakMonthIndex != null && monthlyFocusHours[peakMonthIndex] > 0f) {
                add("Highest monthly focus volume appeared in ${MONTH_FULL_NAMES[peakMonthIndex]}.")
            }
        }
    }

    private fun buildCorrelations(
        focusSessions: List<FocusSession>,
        moods: List<MoodRecord>,
        completions: List<HabitCompletion>,
    ): List<CorrelationSeries> {
        val moodByDate = moods.groupBy { it.date }.mapValues { (_, list) ->
            list.map { it.rating }.average().toFloat()
        }
        val focusMinutesByDate = focusSessions.groupBy { it.date }.mapValues { (_, list) ->
            list.sumOf { it.actualDurationSeconds } / 60f
        }
        val habitsCountByDate = completions.groupingBy { it.date }.eachCount()

        val focusMoodPoints = moodByDate.entries.map { (date, avgMood) ->
            (focusMinutesByDate[date] ?: 0f) to avgMood
        }
        val habitMoodPoints = moodByDate.entries.map { (date, avgMood) ->
            (habitsCountByDate[date] ?: 0).toFloat() to avgMood
        }

        return listOf(
            CorrelationSeries("Focus duration vs. mood", focusMoodPoints),
            CorrelationSeries("Habits completed vs. mood", habitMoodPoints),
        )
    }

    private fun buildWellbeingIndicators(
        year: Int,
        yearActiveDays: Int,
        focusSessions: List<FocusSession>,
        moods: List<MoodRecord>,
        reflections: List<ReflectionEntry>,
    ): List<WellbeingIndicator> {
        if (yearActiveDays == 0) return emptyList()

        val moodDays = moods.map { it.date }.toSet().size
        val morningCount = reflections.count { it.type == ReflectionType.MORNING }
        val eveningCount = reflections.count { it.type == ReflectionType.EVENING }

        return listOf(
            WellbeingIndicator(
                title = "Mood check-ins",
                status = "${moods.size} logged",
                description = "Recorded across $moodDays days in $year.",
            ),
            WellbeingIndicator(
                title = "Reflection rhythm",
                status = "${reflections.size} entries",
                description = "$morningCount morning · $eveningCount evening reflections.",
            ),
            WellbeingIndicator(
                title = "Focus consistency",
                status = "$yearActiveDays active days",
                description = "${focusSessions.size} focus sessions logged in $year.",
            ),
        )
    }

    fun selectTab(tab: AnalyticsTab) {
        controls.update { it.copy(selectedTab = tab) }
    }

    fun selectRange(range: AnalyticsRange) {
        controls.update { it.copy(selectedRange = range) }
    }

    fun previousYear() {
        controls.update { it.copy(year = it.year - 1, selectedDayCellId = null) }
    }

    fun nextYear() {
        controls.update { it.copy(year = it.year + 1, selectedDayCellId = null) }
    }

    fun selectHeatmapMode(mode: HeatmapMode) {
        controls.update { it.copy(heatmapMode = mode, selectedDayCellId = null) }
    }

    fun selectDayCell(cell: HeatmapCell) {
        controls.update { it.copy(selectedDayCellId = cell.id) }
    }

    fun dismissDaySheet() {
        controls.update { it.copy(selectedDayCellId = null) }
    }

    companion object {
        private const val MIN_PATTERN_ACTIVE_DAYS = 14

        private val MONTH_FULL_NAMES = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        )

        private fun isoWeekdayFullName(isoDay: Int): String = when (isoDay) {
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            7 -> "Sunday"
            else -> ""
        }
    }
}
