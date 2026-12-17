package com.example.dailyzen.fake

import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusTag
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionPromptConfig
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.Todo
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.domain.repository.AppPolicyRepository
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.FocusTagRepository
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.domain.repository.JournalImageRepository
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import com.example.dailyzen.domain.repository.TodoRepository
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import com.example.dailyzen.domain.util.LocalDateKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeHabitRepository(
    initial: List<Habit> = emptyList(),
) : HabitRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeHabits(includeArchived: Boolean): Flow<List<Habit>> =
        items.map { list ->
            if (includeArchived) list else list.filter { !it.isArchived }
        }

    override fun observeHabitById(habitId: Long): Flow<Habit?> =
        items.map { list -> list.find { it.id == habitId } }

    override suspend fun getHabitById(habitId: Long): Habit? =
        items.value.find { it.id == habitId }

    override suspend fun upsertHabit(habit: Habit): Long {
        val id = if (habit.id == 0L) nextId++ else habit.id
        val normalized = habit.copy(id = id)
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun setArchived(habitId: Long, archived: Boolean) {
        items.update { list ->
            list.map { if (it.id == habitId) it.copy(isArchived = archived) else it }
        }
    }

    override suspend fun deleteHabit(habitId: Long) {
        items.update { list -> list.filterNot { it.id == habitId } }
    }
}

class FakeHabitCompletionRepository(
    initial: List<HabitCompletion> = emptyList(),
) : HabitCompletionRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeCompletionsForDate(date: String): Flow<List<HabitCompletion>> =
        items.map { list -> list.filter { it.date == date } }

    override fun observeCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>> =
        items.map { list -> list.filter { it.habitId == habitId } }

    override fun observeCompletionsInRange(
        startDate: String,
        endDate: String,
    ): Flow<List<HabitCompletion>> =
        items.map { list -> list.filter { it.date in startDate..endDate } }

    override fun observeAllCompletions(): Flow<List<HabitCompletion>> = items

    override suspend fun upsertCompletion(completion: HabitCompletion): Long {
        val existing = items.value.find {
            it.habitId == completion.habitId && it.date == completion.date
        }
        val id = when {
            completion.id != 0L -> completion.id
            existing != null -> existing.id
            else -> nextId++
        }
        val normalized = completion.copy(id = id)
        items.update { list ->
            list.filterNot { it.habitId == completion.habitId && it.date == completion.date } + normalized
        }
        return id
    }

    override suspend fun deleteCompletion(habitId: Long, date: String) {
        items.update { list ->
            list.filterNot { it.habitId == habitId && it.date == date }
        }
    }
}

class FakeFocusTagRepository(
    initial: List<FocusTag> = emptyList(),
) : FocusTagRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeTags(): Flow<List<FocusTag>> = items

    override fun observeTagById(tagId: Long): Flow<FocusTag?> =
        items.map { list -> list.find { it.id == tagId } }

    override suspend fun getTagById(tagId: Long): FocusTag? =
        items.value.find { it.id == tagId }

    override suspend fun upsertTag(tag: FocusTag): Long {
        val id = if (tag.id == 0L) nextId++ else tag.id
        val normalized = tag.copy(id = id)
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun markTagUsed(tagId: Long, usedAtMillis: Long) {
        items.update { list ->
            list.map { if (it.id == tagId) it.copy(lastUsedAtMillis = usedAtMillis) else it }
        }
    }

    override suspend fun deleteTag(tagId: Long) {
        items.update { list -> list.filterNot { it.id == tagId } }
    }

    companion object {
        fun withDefaultTags(): FakeFocusTagRepository = FakeFocusTagRepository(
            FocusTag.DEFAULT_TAG_NAMES.mapIndexed { idx, name ->
                FocusTag(id = (idx + 1).toLong(), name = name, isDefault = true)
            }
        )
    }
}

class FakeFocusSessionRepository(
    initial: List<FocusSession> = emptyList(),
) : FocusSessionRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeAllSessions(): Flow<List<FocusSession>> = items

    override fun observeSessionsForDate(date: String): Flow<List<FocusSession>> =
        items.map { list -> list.filter { it.date == date } }

    override fun observeSessionsInRange(startDate: String, endDate: String): Flow<List<FocusSession>> =
        items.map { list -> list.filter { it.date in startDate..endDate } }

    override fun observeSessionsByTag(tagId: Long): Flow<List<FocusSession>> =
        items.map { list -> list.filter { it.tagId == tagId } }

    override fun observeSessionById(sessionId: Long): Flow<FocusSession?> =
        items.map { list -> list.find { it.id == sessionId } }

    override suspend fun insertSession(session: FocusSession): Long {
        val id = if (session.id == 0L) nextId++ else session.id
        val normalized = session.copy(id = id)
        items.update { it + normalized }
        return id
    }

    override suspend fun updateSession(session: FocusSession) {
        items.update { list ->
            list.map { if (it.id == session.id) session else it }
        }
    }

    override suspend fun deleteSession(sessionId: Long) {
        items.update { list -> list.filterNot { it.id == sessionId } }
    }
}

class FakeMoodRecordRepository(
    initial: List<MoodRecord> = emptyList(),
) : MoodRecordRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeAllRecords(): Flow<List<MoodRecord>> = items

    override fun observeRecordsForDate(date: String): Flow<List<MoodRecord>> =
        items.map { list -> list.filter { it.date == date } }

    override fun observeRecordsInRange(startDate: String, endDate: String): Flow<List<MoodRecord>> =
        items.map { list -> list.filter { it.date in startDate..endDate } }

    override suspend fun upsertRecord(record: MoodRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        val normalized = record.copy(id = id)
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun deleteRecord(recordId: Long) {
        items.update { list -> list.filterNot { it.id == recordId } }
    }
}

class FakeJournalEntryRepository(
    initial: List<JournalEntry> = emptyList(),
) : JournalEntryRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L
    private var nextImageId = 1L

    override fun observeAllEntries(): Flow<List<JournalEntry>> =
        items.map { list -> list.sortedByDescending { it.createdAtMillis } }

    override fun observeEntriesForDate(date: String): Flow<List<JournalEntry>> =
        items.map { list ->
            list.filter { it.date == date }.sortedByDescending { it.createdAtMillis }
        }

    override fun observeEntriesInRange(startDate: String, endDate: String): Flow<List<JournalEntry>> =
        items.map { list ->
            list.filter { it.date in startDate..endDate }.sortedByDescending { it.createdAtMillis }
        }

    override fun observeEntryById(entryId: Long): Flow<JournalEntry?> =
        items.map { list -> list.find { it.id == entryId } }

    override fun searchEntries(query: String): Flow<List<JournalEntry>> =
        items.map { list ->
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.body.contains(query, ignoreCase = true)
            }.sortedByDescending { it.createdAtMillis }
        }

    override suspend fun getEntryById(entryId: Long): JournalEntry? =
        items.value.find { it.id == entryId }

    override suspend fun upsertEntry(entry: JournalEntry): Long {
        val now = System.currentTimeMillis()
        val id = if (entry.id == 0L) nextId++ else entry.id
        val normalizedImages = entry.images.mapIndexed { idx, img ->
            img.copy(
                id = if (img.id == 0L) nextImageId++ else img.id,
                journalEntryId = id,
                sortOrder = if (img.sortOrder == 0) idx else img.sortOrder,
                createdAtMillis = if (img.createdAtMillis == 0L) now else img.createdAtMillis,
            )
        }
        val normalized = entry.copy(
            id = id,
            images = normalizedImages,
            createdAtMillis = if (entry.createdAtMillis == 0L) now else entry.createdAtMillis,
            updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis,
        )
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun deleteEntry(entryId: Long) {
        items.update { list -> list.filterNot { it.id == entryId } }
    }
}

class FakeJournalImageRepository(
    initial: List<JournalImage> = emptyList(),
) : JournalImageRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeImagesForEntry(journalEntryId: Long): Flow<List<JournalImage>> =
        items.map { list -> list.filter { it.journalEntryId == journalEntryId } }

    override suspend fun upsertImage(image: JournalImage): Long {
        val id = if (image.id == 0L) nextId++ else image.id
        val normalized = image.copy(id = id)
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun deleteImage(imageId: Long) {
        items.update { list -> list.filterNot { it.id == imageId } }
    }

    override suspend fun deleteImagesForEntry(journalEntryId: Long) {
        items.update { list -> list.filterNot { it.journalEntryId == journalEntryId } }
    }
}

class FakeReflectionEntryRepository(
    initial: List<ReflectionEntry> = emptyList(),
) : ReflectionEntryRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeAllReflections(): Flow<List<ReflectionEntry>> = items

    override fun observeReflectionsForDate(date: String): Flow<List<ReflectionEntry>> =
        items.map { list -> list.filter { it.date == date } }

    override fun observeReflectionsInRange(
        startDate: String,
        endDate: String,
    ): Flow<List<ReflectionEntry>> =
        items.map { list -> list.filter { it.date in startDate..endDate } }

    override fun observeReflection(date: String, type: ReflectionType): Flow<ReflectionEntry?> =
        items.map { list -> list.find { it.date == date && it.type == type } }

    override suspend fun upsertReflection(entry: ReflectionEntry): Long {
        val existingByDateType = if (entry.id == 0L) {
            items.value.find { it.date == entry.date && it.type == entry.type }
        } else null
        val id = when {
            entry.id != 0L -> entry.id
            existingByDateType != null -> existingByDateType.id
            else -> nextId++
        }
        val now = System.currentTimeMillis()
        val normalized = entry.copy(
            id = id,
            createdAtMillis = existingByDateType?.createdAtMillis
                ?: if (entry.createdAtMillis == 0L) now else entry.createdAtMillis,
            updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis,
        )
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun deleteReflection(reflectionId: Long) {
        items.update { list -> list.filterNot { it.id == reflectionId } }
    }
}

class FakeTodoRepository(
    initial: List<Todo> = emptyList(),
) : TodoRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeAllTodos(): Flow<List<Todo>> = items

    override fun observeTodosForDate(dueDate: String): Flow<List<Todo>> =
        items.map { list -> list.filter { it.dueDate == dueDate } }

    override fun observeCompletedTodosInRange(startDate: String, endDate: String): Flow<List<Todo>> {
        val startMillis = LocalDateKey.startOfDayMillis(startDate)
        val endMillis = LocalDateKey.endOfDayMillis(endDate)
        return items.map { list ->
            list.filter {
                it.isCompleted && (it.completedAtMillis ?: 0L) in startMillis..endMillis
            }
        }
    }

    override fun observeTodoById(todoId: Long): Flow<Todo?> =
        items.map { list -> list.find { it.id == todoId } }

    override suspend fun upsertTodo(todo: Todo): Long {
        val id = if (todo.id == 0L) nextId++ else todo.id
        val now = System.currentTimeMillis()
        val normalized = todo.copy(
            id = id,
            createdAtMillis = if (todo.createdAtMillis == 0L) now else todo.createdAtMillis,
            updatedAtMillis = if (todo.updatedAtMillis == 0L) now else todo.updatedAtMillis,
        )
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun setCompleted(todoId: Long, completed: Boolean, completedAtMillis: Long?) {
        val now = System.currentTimeMillis()
        items.update { list ->
            list.map {
                if (it.id == todoId) {
                    it.copy(
                        isCompleted = completed,
                        completedAtMillis = if (completed) (completedAtMillis ?: now) else null,
                        updatedAtMillis = now,
                    )
                } else {
                    it
                }
            }
        }
    }

    override suspend fun deleteTodo(todoId: Long) {
        items.update { list -> list.filterNot { it.id == todoId } }
    }
}

class FakeAppPolicyRepository(
    initial: List<AppPolicy> = emptyList(),
) : AppPolicyRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeAllPolicies(): Flow<List<AppPolicy>> = items

    override fun observePoliciesForTag(tagId: Long): Flow<List<AppPolicy>> =
        items.map { list -> list.filter { it.tagId == tagId } }

    override fun observeGlobalPolicies(): Flow<List<AppPolicy>> =
        items.map { list -> list.filter { it.tagId == null } }

    override suspend fun upsertPolicy(policy: AppPolicy): Long {
        val existing = if (policy.id == 0L) {
            items.value.find { it.packageName == policy.packageName && it.tagId == policy.tagId }
        } else null
        val id = when {
            policy.id != 0L -> policy.id
            existing != null -> existing.id
            else -> nextId++
        }
        val normalized = policy.copy(id = id)
        items.update { list ->
            if (list.any { it.id == id }) list.map { if (it.id == id) normalized else it }
            else list + normalized
        }
        return id
    }

    override suspend fun setBlocked(packageName: String, tagId: Long?, blocked: Boolean) {
        items.update { list ->
            list.map {
                if (it.packageName == packageName && it.tagId == tagId) {
                    it.copy(isBlocked = blocked)
                } else {
                    it
                }
            }
        }
    }

    override suspend fun deletePolicy(policyId: Long) {
        items.update { list -> list.filterNot { it.id == policyId } }
    }
}

class FakeUserPreferencesRepository(
    initialOnboarding: OnboardingAnswers = OnboardingAnswers(),
    initialSettings: UserSettings = UserSettings(),
    initialPrompts: ReflectionPromptConfig = ReflectionPromptConfig(),
) : UserPreferencesRepository {
    private val onboarding = MutableStateFlow(initialOnboarding)
    private val settings = MutableStateFlow(initialSettings)
    private val prompts = MutableStateFlow(initialPrompts)

    override fun observeOnboardingAnswers(): Flow<OnboardingAnswers> = onboarding

    override fun observeUserSettings(): Flow<UserSettings> = settings

    override fun observeReflectionPromptConfig(): Flow<ReflectionPromptConfig> = prompts

    override suspend fun saveOnboardingAnswers(answers: OnboardingAnswers) {
        onboarding.value = answers
    }

    override suspend fun updateUserSettings(transform: (UserSettings) -> UserSettings) {
        settings.update(transform)
    }

    override suspend fun updateReflectionPromptConfig(config: ReflectionPromptConfig) {
        prompts.update { current ->
            val sanitizedMorning = config.morningPrompts
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { current.morningPrompts }
            val sanitizedEvening = config.eveningPrompts
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { current.eveningPrompts }
            ReflectionPromptConfig(
                morningPrompts = sanitizedMorning,
                eveningPrompts = sanitizedEvening,
            )
        }
    }
}
