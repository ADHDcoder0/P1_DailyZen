package com.example.dailyzen.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.AllStreaksSummary
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.TodoPriority
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import com.example.dailyzen.domain.repository.TodoRepository
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import com.example.dailyzen.domain.usecase.ObserveStreaksUseCase
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.ui.components.DateSelectorDay
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.buildWeekDays
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel internal constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val habitRepository: HabitRepository,
    private val habitCompletionRepository: HabitCompletionRepository,
    private val todoRepository: TodoRepository,
    private val reflectionEntryRepository: ReflectionEntryRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val moodRecordRepository: MoodRecordRepository,
    observeStreaksUseCase: ObserveStreaksUseCase,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        userPreferencesRepository: UserPreferencesRepository,
        habitRepository: HabitRepository,
        habitCompletionRepository: HabitCompletionRepository,
        todoRepository: TodoRepository,
        reflectionEntryRepository: ReflectionEntryRepository,
        focusSessionRepository: FocusSessionRepository,
        moodRecordRepository: MoodRecordRepository,
        observeStreaksUseCase: ObserveStreaksUseCase,
    ) : this(
        userPreferencesRepository = userPreferencesRepository,
        habitRepository = habitRepository,
        habitCompletionRepository = habitCompletionRepository,
        todoRepository = todoRepository,
        reflectionEntryRepository = reflectionEntryRepository,
        focusSessionRepository = focusSessionRepository,
        moodRecordRepository = moodRecordRepository,
        observeStreaksUseCase = observeStreaksUseCase,
        clockMillis = { System.currentTimeMillis() },
    )

    private data class MoodSheetDraft(
        val show: Boolean = false,
        val mood: MoodLevel? = null,
        val note: String = "",
    )

    private data class PrefsAndStreaks(
        val settings: UserSettings,
        val onboarding: OnboardingAnswers,
        val streaks: AllStreaksSummary,
    )

    private data class DaySnapshot(
        val dayIndex: Int,
        val dateKey: String,
        val weekDays: List<DateSelectorDay>,
        val isToday: Boolean,
        val isFutureDay: Boolean,
        val morningDone: Boolean,
        val eveningDone: Boolean,
        val habits: List<HomeHabitItem>,
        val completedHabitIds: Set<Long>,
        val tasks: List<HomeTaskItem>,
        val completedTaskIds: Set<Long>,
        val focusedMinutes: Int,
    )

    private val initialNow = clockMillis()
    private val initialWeekDays = buildWeekDays(initialNow)
    private val initialTodayKey = LocalDateKey.fromEpochMillis(initialNow)
    private val initialDayIndex = computeTodayIndex(initialNow)

    private val selectedDayIndex = MutableStateFlow(initialDayIndex)
    private val moodSheetDraft = MutableStateFlow(MoodSheetDraft())
    private var latestSnapshot: DaySnapshot? = null

    private val prefsFlow = combine(
        userPreferencesRepository.observeUserSettings(),
        userPreferencesRepository.observeOnboardingAnswers(),
        observeStreaksUseCase.observeAllStreaks(initialTodayKey),
    ) { settings, onboarding, streaks ->
        PrefsAndStreaks(settings = settings, onboarding = onboarding, streaks = streaks)
    }

    private val dayDataFlow = selectedDayIndex.flatMapLatest { idx ->
        val now = clockMillis()
        val weekDays = buildWeekDays(now)
        val safeIdx = idx.coerceIn(0, (weekDays.size - 1).coerceAtLeast(0))
        val selectedDay = weekDays[safeIdx]
        val dateKey = LocalDateKey.fromEpochMillis(selectedDay.epochMillis)
        val todayKey = LocalDateKey.fromEpochMillis(now)
        val selectedEpoch = LocalDateKey.toEpochDay(dateKey)
        val todayEpoch = LocalDateKey.toEpochDay(todayKey)
        val isoDay = LocalDateKey.dayOfWeekIso(dateKey)

        combine(
            habitRepository.observeHabits(includeArchived = false),
            habitCompletionRepository.observeCompletionsForDate(dateKey),
            reflectionEntryRepository.observeReflectionsForDate(dateKey),
            focusSessionRepository.observeSessionsForDate(dateKey),
            todoRepository.observeAllTodos(),
        ) { habits, completions, reflections, sessions, todos ->
            val completedHabitIds = completions.map { it.habitId }.toSet()
            val scheduledHabits = habits.filter {
                it.scheduledDays.isEmpty() || isoDay in it.scheduledDays
            }
            val habitItems = scheduledHabits.mapIndexed { index, habit ->
                HomeHabitItem(
                    id = habit.id.toString(),
                    title = habit.title,
                    done = habit.id in completedHabitIds,
                    kindIndex = index,
                )
            }

            val relevantTodos = todos
                .filter { todo ->
                    !todo.isCompleted ||
                        todo.completedAtMillis?.let { LocalDateKey.fromEpochMillis(it) == dateKey } == true
                }
                .sortedWith(
                    compareBy<com.example.dailyzen.domain.model.Todo> { it.isCompleted }
                        .thenByDescending { it.priority.ordinal }
                        .thenBy { it.createdAtMillis }
                )
            val completedTaskIds = relevantTodos.filter { it.isCompleted }.map { it.id }.toSet()
            val taskItems = relevantTodos.map { todo ->
                HomeTaskItem(
                    id = todo.id.toString(),
                    title = todo.title,
                    priority = when (todo.priority) {
                        TodoPriority.LOW -> "Low"
                        TodoPriority.NORMAL -> "Normal"
                        TodoPriority.HIGH -> "High"
                    },
                    done = todo.isCompleted,
                )
            }

            val focusedSeconds = sessions
                .filter { it.mode == FocusMode.FOCUS && it.status != FocusSessionStatus.CANCELLED }
                .sumOf { it.actualDurationSeconds }
            val focusedMinutes = if (focusedSeconds > 0) {
                ((focusedSeconds + 30) / 60).coerceAtLeast(1)
            } else {
                0
            }

            DaySnapshot(
                dayIndex = safeIdx,
                dateKey = dateKey,
                weekDays = weekDays,
                isToday = selectedEpoch == todayEpoch,
                isFutureDay = selectedEpoch > todayEpoch,
                morningDone = reflections.any { it.type == ReflectionType.MORNING },
                eveningDone = reflections.any { it.type == ReflectionType.EVENING },
                habits = habitItems,
                completedHabitIds = completedHabitIds,
                tasks = taskItems,
                completedTaskIds = completedTaskIds,
                focusedMinutes = focusedMinutes,
            )
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        prefsFlow,
        dayDataFlow,
        moodSheetDraft,
    ) { prefs, day, moodDraft ->
        latestSnapshot = day
        val displayName = prefs.settings.displayName.ifBlank { prefs.onboarding.displayName }
        val promptIdx = (LocalDateKey.dayOfWeekIso(day.dateKey) - 1)
            .coerceIn(DefaultDailyPrompts.indices)
        HomeUiState(
            isLoading = false,
            errorMessage = null,
            userName = displayName,
            greetingPeriod = computeGreetingPeriod(clockMillis()),
            weekDays = day.weekDays,
            selectedDayIndex = day.dayIndex,
            selectedDateLabel = day.weekDays.getOrNull(day.dayIndex)?.accessibilityLabel.orEmpty(),
            isToday = day.isToday,
            isFutureDay = day.isFutureDay,
            morningDone = day.morningDone,
            eveningDone = day.eveningDone,
            dailyPrompt = DefaultDailyPrompts[promptIdx],
            isFocusActive = false,
            focusSummary = "${prefs.settings.focusDurationMinutes} min · Pomodoro",
            habits = day.habits,
            tasks = day.tasks,
            streakDays = prefs.streaks.overallStreak.currentStreakDays,
            focusedMinutes = day.focusedMinutes,
            focusGoalMinutes = prefs.settings.dailyFocusGoalMinutes,
            showMoodSheet = moodDraft.show,
            checkInMood = moodDraft.mood,
            checkInNote = moodDraft.note,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createInitialState(),
    )

    private fun createInitialState(): HomeUiState {
        val promptIdx = (LocalDateKey.dayOfWeekIso(initialTodayKey) - 1)
            .coerceIn(DefaultDailyPrompts.indices)
        return HomeUiState(
            isLoading = true,
            userName = "",
            greetingPeriod = computeGreetingPeriod(initialNow),
            weekDays = initialWeekDays,
            selectedDayIndex = initialDayIndex,
            selectedDateLabel = initialWeekDays.getOrNull(initialDayIndex)?.accessibilityLabel.orEmpty(),
            isToday = true,
            isFutureDay = false,
            dailyPrompt = DefaultDailyPrompts[promptIdx],
        )
    }

    fun selectDay(index: Int) {
        selectedDayIndex.value = index.coerceIn(0, 6)
    }

    fun toggleHabit(id: String) {
        val snapshot = latestSnapshot ?: return
        if (snapshot.isFutureDay) return
        val habitId = id.toLongOrNull() ?: return
        val dateKey = snapshot.dateKey
        val wasDone = habitId in snapshot.completedHabitIds

        viewModelScope.launch {
            if (wasDone) {
                habitCompletionRepository.deleteCompletion(habitId, dateKey)
            } else {
                habitCompletionRepository.upsertCompletion(
                    HabitCompletion(
                        habitId = habitId,
                        date = dateKey,
                        completedAtMillis = clockMillis(),
                    )
                )
            }
        }
    }

    fun toggleTask(id: String) {
        val snapshot = latestSnapshot ?: return
        val todoId = id.toLongOrNull() ?: return
        val wasDone = todoId in snapshot.completedTaskIds

        viewModelScope.launch {
            todoRepository.setCompleted(
                todoId = todoId,
                completed = !wasDone,
                completedAtMillis = if (!wasDone) clockMillis() else null,
            )
        }
    }

    fun openMoodSheet() {
        moodSheetDraft.value = MoodSheetDraft(show = true, mood = null, note = "")
    }

    fun dismissMoodSheet() {
        moodSheetDraft.update { it.copy(show = false) }
    }

    fun setCheckInMood(mood: MoodLevel?) {
        moodSheetDraft.update { it.copy(mood = mood) }
    }

    fun setCheckInNote(note: String) {
        moodSheetDraft.update { it.copy(note = note) }
    }

    fun saveMoodCheckIn() {
        val draft = moodSheetDraft.value
        val mood = draft.mood ?: return
        val dateKey = latestSnapshot?.dateKey ?: LocalDateKey.fromEpochMillis(clockMillis())
        val note = draft.note.trim().ifEmpty { null }

        viewModelScope.launch {
            moodRecordRepository.upsertRecord(
                MoodRecord(
                    rating = mood.level,
                    period = MoodPeriod.GENERAL,
                    date = dateKey,
                    recordedAtMillis = clockMillis(),
                    note = note,
                )
            )
            moodSheetDraft.value = MoodSheetDraft(show = false, mood = null, note = "")
        }
    }

    private fun computeGreetingPeriod(epochMillis: Long): String {
        val hour = Calendar.getInstance().apply { timeInMillis = epochMillis }
            .get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "morning"
            hour < 17 -> "afternoon"
            else -> "evening"
        }
    }

    private fun computeTodayIndex(epochMillis: Long): Int {
        val dayOfWeek = Calendar.getInstance().apply { timeInMillis = epochMillis }
            .get(Calendar.DAY_OF_WEEK)
        return if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
    }
}
