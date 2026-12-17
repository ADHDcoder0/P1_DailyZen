package com.example.dailyzen.data.mapper

import com.example.dailyzen.core.database.entity.AppPolicyEntity
import com.example.dailyzen.core.database.entity.FocusSessionEntity
import com.example.dailyzen.core.database.entity.FocusTagEntity
import com.example.dailyzen.core.database.entity.HabitCompletionEntity
import com.example.dailyzen.core.database.entity.HabitEntity
import com.example.dailyzen.core.database.entity.JournalEntryEntity
import com.example.dailyzen.core.database.entity.JournalEntryWithImages
import com.example.dailyzen.core.database.entity.JournalImageEntity
import com.example.dailyzen.core.database.entity.MoodRecordEntity
import com.example.dailyzen.core.database.entity.ReflectionEntryEntity
import com.example.dailyzen.core.database.entity.TodoEntity
import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusTag
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.Todo

fun HabitEntity.toDomain(): Habit =
    Habit(
        id = id,
        title = title,
        description = description,
        scheduledDays = scheduledDays,
        targetPerDay = targetPerDay,
        colorToken = colorToken,
        isArchived = isArchived,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun Habit.toEntity(): HabitEntity =
    HabitEntity(
        id = id,
        title = title,
        description = description,
        scheduledDays = scheduledDays,
        targetPerDay = targetPerDay,
        colorToken = colorToken,
        isArchived = isArchived,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun HabitCompletionEntity.toDomain(): HabitCompletion =
    HabitCompletion(
        id = id,
        habitId = habitId,
        date = date,
        completedAtMillis = completedAtMillis,
        count = count,
        note = note
    )

fun HabitCompletion.toEntity(): HabitCompletionEntity =
    HabitCompletionEntity(
        id = id,
        habitId = habitId,
        date = date,
        completedAtMillis = completedAtMillis,
        count = count,
        note = note
    )

fun FocusTagEntity.toDomain(): FocusTag =
    FocusTag(
        id = id,
        name = name,
        colorToken = colorToken,
        isDefault = isDefault,
        lastUsedAtMillis = lastUsedAtMillis,
        createdAtMillis = createdAtMillis
    )

fun FocusTag.toEntity(): FocusTagEntity =
    FocusTagEntity(
        id = id,
        name = name,
        colorToken = colorToken,
        isDefault = isDefault,
        lastUsedAtMillis = lastUsedAtMillis,
        createdAtMillis = createdAtMillis
    )

fun FocusSessionEntity.toDomain(): FocusSession =
    FocusSession(
        id = id,
        tagId = tagId,
        tagName = tagName,
        mode = mode,
        plannedDurationSeconds = plannedDurationSeconds,
        actualDurationSeconds = actualDurationSeconds,
        status = status,
        date = date,
        startedAtMillis = startedAtMillis,
        endedAtMillis = endedAtMillis,
        completionMood = completionMood,
        note = note
    )

fun FocusSession.toEntity(): FocusSessionEntity =
    FocusSessionEntity(
        id = id,
        tagId = tagId,
        tagName = tagName,
        mode = mode,
        plannedDurationSeconds = plannedDurationSeconds,
        actualDurationSeconds = actualDurationSeconds,
        status = status,
        date = date,
        startedAtMillis = startedAtMillis,
        endedAtMillis = endedAtMillis,
        completionMood = completionMood,
        note = note
    )

fun MoodRecordEntity.toDomain(): MoodRecord =
    MoodRecord(
        id = id,
        rating = rating,
        period = period,
        date = date,
        recordedAtMillis = recordedAtMillis,
        note = note
    )

fun MoodRecord.toEntity(): MoodRecordEntity =
    MoodRecordEntity(
        id = id,
        rating = rating,
        period = period,
        date = date,
        recordedAtMillis = recordedAtMillis,
        note = note
    )

fun JournalImageEntity.toDomain(): JournalImage =
    JournalImage(
        id = id,
        journalEntryId = journalEntryId,
        uri = uri,
        caption = caption,
        sortOrder = sortOrder,
        createdAtMillis = createdAtMillis
    )

fun JournalImage.toEntity(): JournalImageEntity =
    JournalImageEntity(
        id = id,
        journalEntryId = journalEntryId,
        uri = uri,
        caption = caption,
        sortOrder = sortOrder,
        createdAtMillis = createdAtMillis
    )

fun JournalEntryWithImages.toDomain(): JournalEntry =
    JournalEntry(
        id = entry.id,
        title = entry.title,
        body = entry.body,
        date = entry.date,
        moodRating = entry.moodRating,
        promptUsed = entry.promptUsed,
        images = images.sortedWith(compareBy<JournalImageEntity> { it.sortOrder }.thenBy { it.id })
            .map { it.toDomain() },
        createdAtMillis = entry.createdAtMillis,
        updatedAtMillis = entry.updatedAtMillis
    )

fun JournalEntry.toEntity(): JournalEntryEntity =
    JournalEntryEntity(
        id = id,
        title = title,
        body = body,
        date = date,
        moodRating = moodRating,
        promptUsed = promptUsed,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun ReflectionEntryEntity.toDomain(): ReflectionEntry =
    ReflectionEntry(
        id = id,
        type = type,
        date = date,
        answers = answers,
        moodRating = moodRating,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun ReflectionEntry.toEntity(): ReflectionEntryEntity =
    ReflectionEntryEntity(
        id = id,
        type = type,
        date = date,
        answers = answers,
        moodRating = moodRating,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun TodoEntity.toDomain(): Todo =
    Todo(
        id = id,
        title = title,
        note = note,
        priority = priority,
        dueDate = dueDate,
        isCompleted = isCompleted,
        completedAtMillis = completedAtMillis,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun Todo.toEntity(): TodoEntity =
    TodoEntity(
        id = id,
        title = title,
        note = note,
        priority = priority,
        dueDate = dueDate,
        isCompleted = isCompleted,
        completedAtMillis = completedAtMillis,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun AppPolicyEntity.toDomain(): AppPolicy =
    AppPolicy(
        id = id,
        packageName = packageName,
        appLabel = appLabel,
        tagId = tagId,
        isBlocked = isBlocked,
        scheduleType = scheduleType,
        windowStartTime = windowStartTime,
        windowEndTime = windowEndTime,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

fun AppPolicy.toEntity(): AppPolicyEntity =
    AppPolicyEntity(
        id = id,
        packageName = packageName,
        appLabel = appLabel,
        tagId = tagId,
        isBlocked = isBlocked,
        scheduleType = scheduleType,
        windowStartTime = windowStartTime,
        windowEndTime = windowEndTime,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
