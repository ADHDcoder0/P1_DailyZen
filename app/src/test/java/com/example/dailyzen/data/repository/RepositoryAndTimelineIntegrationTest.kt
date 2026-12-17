package com.example.dailyzen.data.repository

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.dailyzen.core.database.DailyZenDatabase
import com.example.dailyzen.core.database.DatabaseMigrations
import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.TimelineItemKind
import com.example.dailyzen.domain.model.Todo
import com.example.dailyzen.domain.model.TodoPriority
import com.example.dailyzen.domain.usecase.GetDailyTimelineUseCase
import com.example.dailyzen.domain.util.LocalDateKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class RepositoryAndTimelineIntegrationTest {

    private lateinit var db: DailyZenDatabase
    private lateinit var habitRepo: HabitRepositoryImpl
    private lateinit var completionRepo: HabitCompletionRepositoryImpl
    private lateinit var focusTagRepo: FocusTagRepositoryImpl
    private lateinit var focusSessionRepo: FocusSessionRepositoryImpl
    private lateinit var moodRepo: MoodRecordRepositoryImpl
    private lateinit var journalRepo: JournalEntryRepositoryImpl
    private lateinit var reflectionRepo: ReflectionEntryRepositoryImpl
    private lateinit var todoRepo: TodoRepositoryImpl
    private lateinit var appPolicyRepo: AppPolicyRepositoryImpl
    private lateinit var getDailyTimeline: GetDailyTimelineUseCase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DailyZenDatabase::class.java
        )
            .addCallback(DatabaseMigrations.DefaultFocusTagsCallback())
            .allowMainThreadQueries()
            .build()

        habitRepo = HabitRepositoryImpl(db.habitDao())
        completionRepo = HabitCompletionRepositoryImpl(db.habitCompletionDao())
        focusTagRepo = FocusTagRepositoryImpl(db.focusTagDao())
        focusSessionRepo = FocusSessionRepositoryImpl(db.focusSessionDao())
        moodRepo = MoodRecordRepositoryImpl(db.moodRecordDao())
        journalRepo = JournalEntryRepositoryImpl(db, db.journalEntryDao(), db.journalImageDao())
        reflectionRepo = ReflectionEntryRepositoryImpl(db.reflectionEntryDao())
        todoRepo = TodoRepositoryImpl(db.todoDao())
        appPolicyRepo = AppPolicyRepositoryImpl(db.appPolicyDao())
        getDailyTimeline = GetDailyTimelineUseCase(
            habitRepository = habitRepo,
            habitCompletionRepository = completionRepo,
            focusSessionRepository = focusSessionRepo,
            moodRecordRepository = moodRepo,
            journalEntryRepository = journalRepo,
            reflectionEntryRepository = reflectionRepo,
            todoRepository = todoRepo
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun journalUpdatePreservesAndSyncsImagesWithoutCascadeLoss() = runTest {
        val entryId = journalRepo.upsertEntry(
            JournalEntry(
                title = "Morning Walk",
                body = "Crisp air",
                date = "2026-12-16",
                moodRating = 4,
                images = listOf(
                    JournalImage(journalEntryId = 0L, uri = "content://img/1", sortOrder = 0),
                    JournalImage(journalEntryId = 0L, uri = "content://img/2", sortOrder = 1)
                ),
                createdAtMillis = 1_000L,
                updatedAtMillis = 1_000L
            )
        )

        val saved = journalRepo.getEntryById(entryId)!!
        assertEquals(2, saved.images.size)

        // Update text and keep only one image
        journalRepo.upsertEntry(
            saved.copy(
                title = "Morning Walk Updated",
                images = listOf(saved.images.first())
            )
        )

        val updated = journalRepo.getEntryById(entryId)!!
        assertEquals("Morning Walk Updated", updated.title)
        assertEquals(1, updated.images.size)
        assertEquals("content://img/1", updated.images.single().uri)

        val searchResults = journalRepo.searchEntries("Updated").first()
        assertEquals(1, searchResults.size)
    }

    @Test
    fun reflectionCodecAndAppPolicyGlobalNullTagWorkCorrectly() = runTest {
        val specialAnswers = listOf(
            ReflectionPromptAnswer("Prompt: \"1\"?", "Line 1\nLine 2; DZ1: tricky:chars"),
            ReflectionPromptAnswer("Empty answer?", "")
        )
        reflectionRepo.upsertReflection(
            ReflectionEntry(
                type = ReflectionType.MORNING,
                date = "2026-12-16",
                answers = specialAnswers,
                moodRating = 5,
                createdAtMillis = 100L,
                updatedAtMillis = 100L
            )
        )
        val loadedReflection = reflectionRepo.observeReflection("2026-12-16", ReflectionType.MORNING).first()!!
        assertEquals(specialAnswers, loadedReflection.answers)

        appPolicyRepo.upsertPolicy(
            AppPolicy(packageName = "com.video.app", appLabel = "Video", tagId = null, isBlocked = true)
        )
        appPolicyRepo.setBlocked(packageName = "com.video.app", tagId = null, blocked = false)
        val global = appPolicyRepo.observeGlobalPolicies().first().single()
        assertEquals(false, global.isBlocked)
    }

    @Test
    fun timelineIsAssembledAcrossSixSeparateTablesInReverseChronologicalOrder() = runTest {
        val date = "2026-12-16"
        val dayStart = LocalDateKey.startOfDayMillis(date)

        assertTrue(getDailyTimeline(date).first().isEmpty())

        val habitId = habitRepo.upsertHabit(
            Habit(title = "Drink water", createdAtMillis = dayStart, updatedAtMillis = dayStart)
        )
        completionRepo.upsertCompletion(
            HabitCompletion(habitId = habitId, date = date, completedAtMillis = dayStart + 10_000L)
        )

        reflectionRepo.upsertReflection(
            ReflectionEntry(
                type = ReflectionType.MORNING,
                date = date,
                answers = listOf(ReflectionPromptAnswer("Focus?", "Deep coding")),
                moodRating = 4,
                createdAtMillis = dayStart + 20_000L,
                updatedAtMillis = dayStart + 20_000L
            )
        )

        val tagId = focusTagRepo.observeTags().first().first().id
        focusSessionRepo.insertSession(
            FocusSession(
                tagId = tagId,
                tagName = "Development",
                mode = FocusMode.FOCUS,
                plannedDurationSeconds = 1500,
                actualDurationSeconds = 1500,
                status = FocusSessionStatus.COMPLETED,
                date = date,
                startedAtMillis = dayStart + 25_000L,
                endedAtMillis = dayStart + 30_000L
            )
        )

        val todoId = todoRepo.upsertTodo(
            Todo(title = "Write tests", priority = TodoPriority.HIGH, dueDate = date)
        )
        todoRepo.setCompleted(todoId, completed = true, completedAtMillis = dayStart + 40_000L)

        journalRepo.upsertEntry(
            JournalEntry(
                title = "Evening Notes",
                body = "Calm wrap-up",
                date = date,
                moodRating = 5,
                createdAtMillis = dayStart + 50_000L,
                updatedAtMillis = dayStart + 50_000L
            )
        )

        moodRepo.upsertRecord(
            MoodRecord(
                rating = 5,
                period = MoodPeriod.EVENING,
                date = date,
                recordedAtMillis = dayStart + 60_000L,
                note = "Great energy"
            )
        )

        val timeline = getDailyTimeline(date).first()
        assertEquals(6, timeline.size)
        assertEquals(
            listOf(
                TimelineItemKind.MOOD_RECORD,
                TimelineItemKind.JOURNAL_ENTRY,
                TimelineItemKind.TODO_COMPLETION,
                TimelineItemKind.FOCUS_SESSION,
                TimelineItemKind.REFLECTION_ENTRY,
                TimelineItemKind.HABIT_COMPLETION
            ),
            timeline.map { it.kind }
        )
        assertEquals("Drink water", timeline.last().title)
        assertEquals(25, timeline[3].durationMinutes)

        // Multi-day range includes items across dates
        val prevDate = "2026-12-15"
        val prevStart = LocalDateKey.startOfDayMillis(prevDate)
        moodRepo.upsertRecord(
            MoodRecord(
                rating = 3,
                period = MoodPeriod.MORNING,
                date = prevDate,
                recordedAtMillis = prevStart + 5_000L
            )
        )
        assertEquals(7, getDailyTimeline(prevDate, date).first().size)
    }
}
