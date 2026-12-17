package com.example.dailyzen.domain.usecase

import com.example.dailyzen.domain.model.DailyTimelineItem
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.TimelineItemKind
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import com.example.dailyzen.domain.repository.TodoRepository
import com.example.dailyzen.domain.util.LocalDateKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Dynamically builds the chronological daily/range timeline across separate domain tables
 * rather than storing duplicate event rows in a single table.
 */
class GetDailyTimelineUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val habitCompletionRepository: HabitCompletionRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val moodRecordRepository: MoodRecordRepository,
    private val journalEntryRepository: JournalEntryRepository,
    private val reflectionEntryRepository: ReflectionEntryRepository,
    private val todoRepository: TodoRepository
) {
    operator fun invoke(date: String): Flow<List<DailyTimelineItem>> =
        invoke(startDate = date, endDate = date)

    operator fun invoke(startDate: String, endDate: String): Flow<List<DailyTimelineItem>> {
        val productivityFlow = combine(
            habitRepository.observeHabits(includeArchived = true),
            habitCompletionRepository.observeCompletionsInRange(startDate, endDate),
            focusSessionRepository.observeSessionsInRange(startDate, endDate),
            moodRecordRepository.observeRecordsInRange(startDate, endDate)
        ) { habits, completions, sessions, moods ->
            val habitTitles = habits.associate { it.id to it.title }
            buildList {
                completions.forEach { completion ->
                    add(
                        DailyTimelineItem(
                            stableId = "habit_${completion.id}",
                            sourceId = completion.id,
                            kind = TimelineItemKind.HABIT_COMPLETION,
                            date = completion.date,
                            timestampMillis = completion.completedAtMillis,
                            title = habitTitles[completion.habitId] ?: "Habit",
                            subtitle = completion.note
                        )
                    )
                }
                sessions.forEach { session ->
                    val modeLabel = when (session.mode) {
                        FocusMode.FOCUS -> "Focus"
                        FocusMode.SHORT_BREAK -> "Short break"
                        FocusMode.LONG_BREAK -> "Long break"
                    }
                    val statusLabel = when (session.status) {
                        FocusSessionStatus.COMPLETED -> "Completed"
                        FocusSessionStatus.INTERRUPTED -> "Interrupted"
                        FocusSessionStatus.CANCELLED -> "Cancelled"
                    }
                    val minutes = if (session.actualDurationSeconds > 0) {
                        ((session.actualDurationSeconds + 30) / 60).coerceAtLeast(1)
                    } else {
                        0
                    }
                    add(
                        DailyTimelineItem(
                            stableId = "focus_${session.id}",
                            sourceId = session.id,
                            kind = TimelineItemKind.FOCUS_SESSION,
                            date = session.date,
                            timestampMillis = session.endedAtMillis.takeIf { it > 0L }
                                ?: session.startedAtMillis,
                            title = session.tagName,
                            subtitle = "$modeLabel · $statusLabel",
                            durationMinutes = minutes,
                            moodRating = session.completionMood
                        )
                    )
                }
                moods.forEach { mood ->
                    val periodTitle = when (mood.period) {
                        MoodPeriod.MORNING -> "Morning check-in"
                        MoodPeriod.EVENING -> "Evening check-in"
                        MoodPeriod.GENERAL -> "Mood check-in"
                    }
                    add(
                        DailyTimelineItem(
                            stableId = "mood_${mood.id}",
                            sourceId = mood.id,
                            kind = TimelineItemKind.MOOD_RECORD,
                            date = mood.date,
                            timestampMillis = mood.recordedAtMillis,
                            title = periodTitle,
                            subtitle = mood.note,
                            moodRating = mood.rating
                        )
                    )
                }
            }
        }

        val reflectionAndTaskFlow = combine(
            journalEntryRepository.observeEntriesInRange(startDate, endDate),
            reflectionEntryRepository.observeReflectionsInRange(startDate, endDate),
            todoRepository.observeCompletedTodosInRange(startDate, endDate)
        ) { journals, reflections, completedTodos ->
            buildList {
                journals.forEach { entry ->
                    add(
                        DailyTimelineItem(
                            stableId = "journal_${entry.id}",
                            sourceId = entry.id,
                            kind = TimelineItemKind.JOURNAL_ENTRY,
                            date = entry.date,
                            timestampMillis = entry.createdAtMillis.takeIf { it > 0L }
                                ?: LocalDateKey.startOfDayMillis(entry.date),
                            title = entry.title.ifBlank { "Untitled entry" },
                            subtitle = entry.body,
                            moodRating = entry.moodRating
                        )
                    )
                }
                reflections.forEach { reflection ->
                    val title = when (reflection.type) {
                        ReflectionType.MORNING -> "Morning preparation"
                        ReflectionType.EVENING -> "Evening reflection"
                    }
                    val preview = reflection.answers
                        .firstOrNull { it.answer.isNotBlank() }
                        ?.let { "${it.prompt}\n${it.answer}" }
                    add(
                        DailyTimelineItem(
                            stableId = "reflection_${reflection.id}",
                            sourceId = reflection.id,
                            kind = TimelineItemKind.REFLECTION_ENTRY,
                            date = reflection.date,
                            timestampMillis = reflection.createdAtMillis.takeIf { it > 0L }
                                ?: LocalDateKey.startOfDayMillis(reflection.date),
                            title = title,
                            subtitle = preview,
                            moodRating = reflection.moodRating
                        )
                    )
                }
                completedTodos.forEach { todo ->
                    val timestamp = todo.completedAtMillis ?: todo.updatedAtMillis
                    val dateKey = todo.completedAtMillis?.let { LocalDateKey.fromEpochMillis(it) }
                        ?: todo.dueDate
                        ?: startDate
                    add(
                        DailyTimelineItem(
                            stableId = "todo_${todo.id}",
                            sourceId = todo.id,
                            kind = TimelineItemKind.TODO_COMPLETION,
                            date = dateKey,
                            timestampMillis = timestamp,
                            title = todo.title,
                            subtitle = todo.note
                        )
                    )
                }
            }
        }

        return combine(productivityFlow, reflectionAndTaskFlow) { partA, partB ->
            (partA + partB).sortedWith(
                compareByDescending<DailyTimelineItem> { it.timestampMillis }
                    .thenByDescending { it.sourceId }
            )
        }
    }
}
