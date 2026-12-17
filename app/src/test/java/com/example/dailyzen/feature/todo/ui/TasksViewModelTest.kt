package com.example.dailyzen.feature.todo.ui

import com.example.dailyzen.domain.model.TodoPriority
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeTodoRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val todayKey = "2026-12-16"
    private val nowMillis = LocalDateKey.startOfDayMillis(todayKey) + 12 * 3600_000L

    @Test
    fun createEditDueDatePriorityCompleteAndDeletePersistToRepository() = runTest {
        val repo = FakeTodoRepository()
        val vm = TasksViewModel(repo) { nowMillis }
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        assertTrue(vm.uiState.value.tasks.isEmpty())

        // Create task with High priority and Tomorrow due date
        vm.newTask()
        vm.updateDraftTitle("Submit milestone")
        vm.updateDraftPriority(TaskPriority.High)
        vm.updateDraftDueDate("2026-12-17")
        vm.saveTask()

        val created = vm.uiState.value.tasks.single()
        assertEquals("Submit milestone", created.title)
        assertEquals(TaskPriority.High, created.priority)
        assertEquals("2026-12-17", created.dueDate)
        assertEquals("Tomorrow", created.dueDateLabel)
        assertFalse(created.done)

        // Edit task to Low priority and Today due date
        vm.editTask(created)
        vm.updateDraftTitle("Submit final milestone")
        vm.updateDraftPriority(TaskPriority.Low)
        vm.updateDraftDueDate(todayKey)
        vm.saveTask()

        val edited = vm.uiState.value.tasks.single()
        assertEquals("Submit final milestone", edited.title)
        assertEquals(TaskPriority.Low, edited.priority)
        assertEquals("Today", edited.dueDateLabel)
        assertEquals(TodoPriority.LOW, repo.observeAllTodos().first().single().priority)

        // Complete task
        vm.toggleTask(edited.id)
        assertTrue(vm.uiState.value.tasks.single().done)
        assertTrue(repo.observeAllTodos().first().single().isCompleted)

        // Uncomplete task
        vm.toggleTask(edited.id)
        assertFalse(vm.uiState.value.tasks.single().done)
        assertNull(repo.observeAllTodos().first().single().completedAtMillis)

        // Delete task
        vm.deleteTask(edited.id)
        assertTrue(vm.uiState.value.tasks.isEmpty())
        assertTrue(repo.observeAllTodos().first().isEmpty())

        collectJob.cancel()
    }
}
