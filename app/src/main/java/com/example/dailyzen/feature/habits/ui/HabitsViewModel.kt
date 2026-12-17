package com.example.dailyzen.feature.habits.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.usecase.StreakCalculator
import com.example.dailyzen.domain.util.LocalDateKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel internal constructor(
    private val habitRepository: HabitRepository,
    private val habitCompletionRepository: HabitCompletionRepository,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        habitRepository: HabitRepository,
        habitCompletionRepository: HabitCompletionRepository,
    ) : this(
        habitRepository = habitRepository,
        habitCompletionRepository = habitCompletionRepository,
        clockMillis = { System.currentTimeMillis() },
    )

    private data class EditorDraftState(
        val selectedHabitId: Long? = null,
        val showEditorSheet: Boolean = false,
        val editingId: String? = null,
        val draftTitle: String = "",
        val draftDays: List<String> = HabitWeekdays,
    )

    private val editorState = MutableStateFlow(EditorDraftState())
    private var latestItemsById: Map<Long, HabitPlannerItem> = emptyMap()

    val uiState: StateFlow<HabitsUiState> = combine(
        habitRepository.observeHabits(includeArchived = false),
        habitCompletionRepository.observeAllCompletions(),
        editorState,
    ) { habits, completions, draft ->
        val todayKey = LocalDateKey.fromEpochMillis(clockMillis())
        val todayEpoch = LocalDateKey.toEpochDay(todayKey)
        val completionsByHabit = completions.groupBy { it.habitId }

        val items = habits.map { habit ->
            val completionDates = completionsByHabit[habit.id]
                .orEmpty()
                .map { it.date }
                .toSet()
            val streak = StreakCalculator.calculate(
                activeDates = completionDates,
                today = todayKey,
                scheduledDays = habit.scheduledDays,
            )
            val history = ((todayEpoch - 13)..todayEpoch).map { epoch ->
                val dateKey = LocalDateKey.fromEpochDay(epoch)
                HabitHistoryDay(
                    dateKey = dateKey,
                    dayLabel = isoDayShortLabel(LocalDateKey.dayOfWeekIso(dateKey)),
                    completed = dateKey in completionDates,
                )
            }
            HabitPlannerItem(
                id = habit.id.toString(),
                title = habit.title,
                days = isoDaysToWeekdayLabels(habit.scheduledDays),
                currentStreak = streak.currentStreakDays,
                longestStreak = streak.longestStreakDays,
                completedToday = todayKey in completionDates,
                totalCompletedDays = streak.totalActiveDays,
                recentHistory = history,
            )
        }
        latestItemsById = items.associateBy { it.id.toLong() }

        val selected = draft.selectedHabitId?.let { latestItemsById[it] }
        HabitsUiState(
            habits = items,
            selectedHabit = selected,
            showEditorSheet = draft.showEditorSheet,
            editingId = draft.editingId,
            draftTitle = draft.draftTitle,
            draftDays = draft.draftDays,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitsUiState(),
    )

    fun openHabit(habit: HabitPlannerItem) {
        val id = habit.id.toLongOrNull() ?: return
        editorState.update { it.copy(selectedHabitId = id) }
    }

    fun closeDetail() {
        editorState.update { it.copy(selectedHabitId = null) }
    }

    fun newHabit() {
        editorState.update {
            it.copy(
                showEditorSheet = true,
                editingId = null,
                draftTitle = "",
                draftDays = HabitWeekdays,
            )
        }
    }

    fun editHabit(habit: HabitPlannerItem) {
        editorState.update {
            it.copy(
                showEditorSheet = true,
                editingId = habit.id,
                draftTitle = habit.title,
                draftDays = habit.days,
            )
        }
    }

    fun updateDraftTitle(title: String) {
        editorState.update { it.copy(draftTitle = title) }
    }

    fun toggleDraftDay(day: String) {
        editorState.update { state ->
            val next = if (day in state.draftDays) {
                state.draftDays - day
            } else {
                state.draftDays + day
            }
            state.copy(draftDays = next)
        }
    }

    fun saveHabit() {
        val draft = editorState.value
        val trimmedTitle = draft.draftTitle.trim()
        val scheduledDays = weekdayLabelsToIsoDays(draft.draftDays)
        if (trimmedTitle.isEmpty() || scheduledDays.isEmpty()) return

        val editingLongId = draft.editingId?.toLongOrNull()
        val now = clockMillis()

        viewModelScope.launch {
            val existing = editingLongId?.let { habitRepository.getHabitById(it) }
            val savedId = habitRepository.upsertHabit(
                if (existing != null) {
                    existing.copy(
                        title = trimmedTitle,
                        scheduledDays = scheduledDays,
                        updatedAtMillis = now,
                    )
                } else {
                    Habit(
                        title = trimmedTitle,
                        scheduledDays = scheduledDays,
                        createdAtMillis = now,
                        updatedAtMillis = now,
                    )
                }
            )
            editorState.update {
                it.copy(
                    showEditorSheet = false,
                    editingId = null,
                    selectedHabitId = if (it.selectedHabitId != null) savedId else null,
                )
            }
        }
    }

    fun deleteHabit(id: String) {
        val habitId = id.toLongOrNull() ?: return
        viewModelScope.launch {
            habitRepository.deleteHabit(habitId)
            editorState.update {
                if (it.selectedHabitId == habitId) it.copy(selectedHabitId = null) else it
            }
        }
    }

    fun toggleToday(id: String) {
        val habitId = id.toLongOrNull() ?: return
        val wasCompletedToday = latestItemsById[habitId]?.completedToday ?: return
        val now = clockMillis()
        val todayKey = LocalDateKey.fromEpochMillis(now)

        viewModelScope.launch {
            if (wasCompletedToday) {
                habitCompletionRepository.deleteCompletion(habitId, todayKey)
            } else {
                habitCompletionRepository.upsertCompletion(
                    HabitCompletion(
                        habitId = habitId,
                        date = todayKey,
                        completedAtMillis = now,
                    )
                )
            }
        }
    }

    fun dismissEditor() {
        editorState.update { it.copy(showEditorSheet = false) }
    }

    companion object {
        private val WEEKDAY_TO_ISO = mapOf(
            "Sun" to 7,
            "Mon" to 1,
            "Tue" to 2,
            "Wed" to 3,
            "Thu" to 4,
            "Fri" to 5,
            "Sat" to 6,
        )

        private val ISO_TO_WEEKDAY = WEEKDAY_TO_ISO.entries.associate { (k, v) -> v to k }

        internal fun weekdayLabelsToIsoDays(labels: List<String>): Set<Int> =
            labels.mapNotNull { WEEKDAY_TO_ISO[it] }.toSet()

        internal fun isoDaysToWeekdayLabels(isoDays: Set<Int>): List<String> =
            HabitWeekdays.filter { label -> WEEKDAY_TO_ISO[label] in isoDays }

        private fun isoDayShortLabel(isoDay: Int): String = when (isoDay) {
            1 -> "M"
            2 -> "T"
            3 -> "W"
            4 -> "T"
            5 -> "F"
            6 -> "S"
            7 -> "S"
            else -> ""
        }
    }
}
