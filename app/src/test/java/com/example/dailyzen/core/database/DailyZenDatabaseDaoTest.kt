package com.example.dailyzen.core.database

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.dailyzen.core.database.entity.AppPolicyEntity
import com.example.dailyzen.core.database.entity.FocusSessionEntity
import com.example.dailyzen.core.database.entity.FocusTagEntity
import com.example.dailyzen.core.database.entity.HabitCompletionEntity
import com.example.dailyzen.core.database.entity.HabitEntity
import com.example.dailyzen.core.database.entity.JournalEntryEntity
import com.example.dailyzen.core.database.entity.JournalImageEntity
import com.example.dailyzen.core.database.entity.MoodRecordEntity
import com.example.dailyzen.core.database.entity.ReflectionEntryEntity
import com.example.dailyzen.core.database.entity.TodoEntity
import com.example.dailyzen.domain.model.BlockScheduleType
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.FocusTag
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.TodoPriority
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class DailyZenDatabaseDaoTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var db: DailyZenDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DailyZenDatabase::class.java)
            .addCallback(DatabaseMigrations.DefaultFocusTagsCallback())
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun freshDatabaseSeedsDefaultTagsOnlyAndHasNoSampleHistory() = runTest {
        val tags = db.focusTagDao().observeTags().first()
        assertEquals(FocusTag.DEFAULT_TAG_NAMES.toSet(), tags.map { it.name }.toSet())
        assertTrue(tags.all { it.isDefault })

        assertTrue(db.habitDao().observeHabits(includeArchived = true).first().isEmpty())
        assertTrue(db.habitCompletionDao().observeAll().first().isEmpty())
        assertTrue(db.focusSessionDao().observeAll().first().isEmpty())
        assertTrue(db.moodRecordDao().observeAll().first().isEmpty())
        assertTrue(db.journalEntryDao().observeAllWithImages().first().isEmpty())
        assertTrue(db.reflectionEntryDao().observeAll().first().isEmpty())
        assertTrue(db.todoDao().observeAll().first().isEmpty())
        assertTrue(db.appPolicyDao().observeAll().first().isEmpty())
    }

    @Test
    fun allTenDaosSupportCrudAndForeignKeyCascades() = runTest {
        val habitId = db.habitDao().insert(
            HabitEntity(
                title = "Read 15 min",
                scheduledDays = setOf(1, 3, 5),
                createdAtMillis = 100L,
                updatedAtMillis = 100L
            )
        )
        db.habitCompletionDao().upsert(
            HabitCompletionEntity(
                habitId = habitId,
                date = "2026-12-16",
                completedAtMillis = 200L
            )
        )
        assertEquals(1, db.habitCompletionDao().observeForHabit(habitId).first().size)

        val customTagId = db.focusTagDao().insert(
            FocusTagEntity(name = "Deep Work", createdAtMillis = 150L)
        )
        val sessionId = db.focusSessionDao().insert(
            FocusSessionEntity(
                tagId = customTagId,
                tagName = "Deep Work",
                mode = FocusMode.FOCUS,
                plannedDurationSeconds = 1500,
                actualDurationSeconds = 1500,
                status = FocusSessionStatus.COMPLETED,
                date = "2026-12-16",
                startedAtMillis = 300L,
                endedAtMillis = 1800L,
                completionMood = 4
            )
        )
        db.appPolicyDao().insert(
            AppPolicyEntity(
                packageName = "com.example.distraction",
                appLabel = "Distraction",
                tagId = customTagId,
                scheduleType = BlockScheduleType.FOCUS_ONLY
            )
        )
        assertEquals(1, db.appPolicyDao().observeForTag(customTagId).first().size)

        // Deleting tag sets session.tagId to null (SET_NULL) and cascades tag-scoped AppPolicy
        db.focusTagDao().deleteById(customTagId)
        val loadedSession = db.focusSessionDao().observeById(sessionId).first()
        assertNotNull(loadedSession)
        assertNull(loadedSession?.tagId)
        assertEquals("Deep Work", loadedSession?.tagName)
        assertTrue(db.appPolicyDao().observeForTag(customTagId).first().isEmpty())

        // Deleting habit cascades completions
        db.habitDao().deleteById(habitId)
        assertTrue(db.habitCompletionDao().observeForHabit(habitId).first().isEmpty())

        // Mood, Reflection, Todo CRUD
        val moodId = db.moodRecordDao().insert(
            MoodRecordEntity(
                rating = 5,
                period = MoodPeriod.MORNING,
                date = "2026-12-16",
                recordedAtMillis = 500L,
                note = "Rested"
            )
        )
        assertEquals(1, db.moodRecordDao().observeForDate("2026-12-16").first().size)
        db.moodRecordDao().deleteById(moodId)
        assertTrue(db.moodRecordDao().observeAll().first().isEmpty())

        val reflectionId = db.reflectionEntryDao().insertOrReplace(
            ReflectionEntryEntity(
                type = ReflectionType.EVENING,
                date = "2026-12-16",
                answers = listOf(ReflectionPromptAnswer("What went well?", "Focused work")),
                moodRating = 4
            )
        )
        assertEquals(
            "Focused work",
            db.reflectionEntryDao().observeByDateAndType("2026-12-16", ReflectionType.EVENING)
                .first()?.answers?.first()?.answer
        )
        db.reflectionEntryDao().deleteById(reflectionId)

        val todoId = db.todoDao().insert(
            TodoEntity(
                title = "Ship persistence",
                priority = TodoPriority.HIGH,
                dueDate = "2026-12-16"
            )
        )
        db.todoDao().setCompleted(todoId, true, 999L, 999L)
        assertTrue(db.todoDao().observeById(todoId).first()?.isCompleted == true)

        // Journal + Image CASCADE
        val journalId = db.journalEntryDao().insert(
            JournalEntryEntity(
                title = "Calm Day",
                body = "Good rhythm",
                date = "2026-12-16",
                createdAtMillis = 1000L,
                updatedAtMillis = 1000L
            )
        )
        db.journalImageDao().insert(
            JournalImageEntity(
                journalEntryId = journalId,
                uri = "content://media/1",
                sortOrder = 0
            )
        )
        assertEquals(1, db.journalEntryDao().getByIdWithImages(journalId)?.images?.size)
        db.journalEntryDao().deleteById(journalId)
        assertTrue(db.journalImageDao().observeForEntry(journalId).first().isEmpty())
    }

    @Test
    fun dataSurvivesDatabaseCloseAndReopenRestart() = runTest {
        val dbFile = tempFolder.newFile("dailyzen_restart_test.db")

        val firstDb = Room.databaseBuilder(context, DailyZenDatabase::class.java, dbFile.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .addCallback(DatabaseMigrations.DefaultFocusTagsCallback())
            .allowMainThreadQueries()
            .build()

        val habitId = firstDb.habitDao().insert(
            HabitEntity(
                title = "Hydrate",
                scheduledDays = setOf(1, 2, 3, 4, 5, 6, 7),
                createdAtMillis = 10L,
                updatedAtMillis = 10L
            )
        )
        firstDb.habitCompletionDao().upsert(
            HabitCompletionEntity(habitId = habitId, date = "2026-12-16", completedAtMillis = 20L)
        )
        val tagId = firstDb.focusTagDao().observeTags().first().first().id
        firstDb.focusSessionDao().insert(
            FocusSessionEntity(
                tagId = tagId,
                tagName = "Studying",
                mode = FocusMode.FOCUS,
                plannedDurationSeconds = 1500,
                actualDurationSeconds = 1500,
                status = FocusSessionStatus.COMPLETED,
                date = "2026-12-16",
                startedAtMillis = 30L,
                endedAtMillis = 1530L
            )
        )
        firstDb.moodRecordDao().insert(
            MoodRecordEntity(
                rating = 4,
                period = MoodPeriod.EVENING,
                date = "2026-12-16",
                recordedAtMillis = 40L,
                note = "Steady"
            )
        )
        val journalId = firstDb.journalEntryDao().insert(
            JournalEntryEntity(
                title = "Restart Check",
                body = "Persisted across process restart",
                date = "2026-12-16",
                moodRating = 5,
                createdAtMillis = 50L,
                updatedAtMillis = 50L
            )
        )
        firstDb.journalImageDao().insert(
            JournalImageEntity(journalEntryId = journalId, uri = "file:///tmp/photo.jpg", sortOrder = 0)
        )
        firstDb.reflectionEntryDao().insertOrReplace(
            ReflectionEntryEntity(
                type = ReflectionType.MORNING,
                date = "2026-12-16",
                answers = listOf(ReflectionPromptAnswer("Priority?", "Finish tests")),
                moodRating = 4,
                createdAtMillis = 60L,
                updatedAtMillis = 60L
            )
        )
        firstDb.todoDao().insert(
            TodoEntity(title = "Verify restart", priority = TodoPriority.HIGH, dueDate = "2026-12-16")
        )
        firstDb.appPolicyDao().insert(
            AppPolicyEntity(packageName = "com.social.app", appLabel = "Social", isBlocked = true)
        )
        firstDb.close()

        // Reopen brand-new Room instance pointing to the exact same file
        val reopenedDb = Room.databaseBuilder(context, DailyZenDatabase::class.java, dbFile.absolutePath)
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        try {
            assertEquals("Hydrate", reopenedDb.habitDao().observeHabits(false).first().single().title)
            assertEquals(1, reopenedDb.habitCompletionDao().observeAll().first().size)
            assertEquals(5, reopenedDb.focusTagDao().observeTags().first().size)
            assertEquals(1, reopenedDb.focusSessionDao().observeAll().first().size)
            assertEquals("Steady", reopenedDb.moodRecordDao().observeAll().first().single().note)

            val journal = reopenedDb.journalEntryDao().observeAllWithImages().first().single()
            assertEquals("Restart Check", journal.entry.title)
            assertEquals("file:///tmp/photo.jpg", journal.images.single().uri)

            val reflection = reopenedDb.reflectionEntryDao().observeAll().first().single()
            assertEquals("Finish tests", reflection.answers.single().answer)

            assertEquals("Verify restart", reopenedDb.todoDao().observeAll().first().single().title)
            assertEquals("com.social.app", reopenedDb.appPolicyDao().observeAll().first().single().packageName)
        } finally {
            reopenedDb.close()
        }
    }
}
