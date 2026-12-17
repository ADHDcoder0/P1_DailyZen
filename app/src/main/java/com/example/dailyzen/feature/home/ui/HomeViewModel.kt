package com.example.dailyzen.feature.home.ui

import androidx.lifecycle.ViewModel
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.buildWeekDays
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private fun createInitialState(): HomeUiState {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "morning"
            hour < 17 -> "afternoon"
            else -> "evening"
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val mondayBasedIdx = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        val week = buildWeekDays(cal.timeInMillis)
        val prompt = DefaultDailyPrompts[cal.get(Calendar.DAY_OF_WEEK) - 1]

        return HomeUiState(
            greetingPeriod = greeting,
            weekDays = week,
            selectedDayIndex = mondayBasedIdx,
            selectedDateLabel = week.getOrNull(mondayBasedIdx)?.accessibilityLabel.orEmpty(),
            isToday = true,
            isFutureDay = false,
            dailyPrompt = prompt,
        )
    }

    fun selectDay(index: Int) {
        _uiState.update { state ->
            val day = state.weekDays.getOrNull(index) ?: return@update state
            val todayEnd = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis
            val todayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis

            state.copy(
                selectedDayIndex = index,
                selectedDateLabel = day.accessibilityLabel,
                isToday = day.epochMillis in todayStart..todayEnd,
                isFutureDay = day.epochMillis > todayEnd,
            )
        }
    }

    fun toggleHabit(id: String) {
        _uiState.update { state ->
            if (state.isFutureDay) return@update state
            state.copy(
                habits = state.habits.map { if (it.id == id) it.copy(done = !it.done) else it }
            )
        }
    }

    fun toggleTask(id: String) {
        _uiState.update { state ->
            state.copy(
                tasks = state.tasks.map { if (it.id == id) it.copy(done = !it.done) else it }
            )
        }
    }

    fun openMoodSheet() {
        _uiState.update { it.copy(showMoodSheet = true, checkInMood = null, checkInNote = "") }
    }

    fun dismissMoodSheet() {
        _uiState.update { it.copy(showMoodSheet = false) }
    }

    fun setCheckInMood(mood: MoodLevel?) {
        _uiState.update { it.copy(checkInMood = mood) }
    }

    fun setCheckInNote(note: String) {
        _uiState.update { it.copy(checkInNote = note) }
    }

    fun saveMoodCheckIn() {
        _uiState.update { it.copy(showMoodSheet = false) }
    }
}
