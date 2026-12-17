package com.example.dailyzen.core.database.converter

import androidx.room.TypeConverter
import com.example.dailyzen.domain.model.BlockScheduleType
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.TodoPriority

class DailyZenTypeConverters {

    @TypeConverter
    fun fromIntSet(days: Set<Int>): String =
        days.sorted().joinToString(separator = ",")

    @TypeConverter
    fun toIntSet(raw: String): Set<Int> {
        if (raw.isBlank()) return emptySet()
        return raw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
    }

    @TypeConverter
    fun fromReflectionAnswers(answers: List<ReflectionPromptAnswer>): String =
        ReflectionAnswerCodec.encode(answers)

    @TypeConverter
    fun toReflectionAnswers(raw: String): List<ReflectionPromptAnswer> =
        ReflectionAnswerCodec.decode(raw)

    @TypeConverter
    fun fromFocusMode(mode: FocusMode): String = mode.name

    @TypeConverter
    fun toFocusMode(raw: String): FocusMode = FocusMode.valueOf(raw)

    @TypeConverter
    fun fromFocusSessionStatus(status: FocusSessionStatus): String = status.name

    @TypeConverter
    fun toFocusSessionStatus(raw: String): FocusSessionStatus = FocusSessionStatus.valueOf(raw)

    @TypeConverter
    fun fromMoodPeriod(period: MoodPeriod): String = period.name

    @TypeConverter
    fun toMoodPeriod(raw: String): MoodPeriod = MoodPeriod.valueOf(raw)

    @TypeConverter
    fun fromReflectionType(type: ReflectionType): String = type.name

    @TypeConverter
    fun toReflectionType(raw: String): ReflectionType = ReflectionType.valueOf(raw)

    @TypeConverter
    fun fromTodoPriority(priority: TodoPriority): String = priority.name

    @TypeConverter
    fun toTodoPriority(raw: String): TodoPriority = TodoPriority.valueOf(raw)

    @TypeConverter
    fun fromBlockScheduleType(type: BlockScheduleType): String = type.name

    @TypeConverter
    fun toBlockScheduleType(raw: String): BlockScheduleType = BlockScheduleType.valueOf(raw)
}
