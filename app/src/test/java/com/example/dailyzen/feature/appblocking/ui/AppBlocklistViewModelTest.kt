package com.example.dailyzen.feature.appblocking.ui

import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.model.BlockScheduleType
import com.example.dailyzen.fake.FakeAppPolicyRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppBlocklistViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun persistsSelectedAppsAndScheduleModeWithoutFakePermissions() = runTest {
        val repo = FakeAppPolicyRepository(
            listOf(
                AppPolicy(
                    id = 1L,
                    packageName = "com.example.social",
                    appLabel = "Social",
                    isBlocked = false,
                    scheduleType = BlockScheduleType.FOCUS_ONLY,
                )
            )
        )
        val vm = AppBlocklistViewModel(repo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val initial = vm.uiState.value
        assertFalse(initial.hasUsageAccess)
        assertFalse(initial.hasOverlayPermission)
        assertEquals(BlockScheduleMode.FocusOnly, initial.scheduleMode)
        assertFalse(initial.apps.single().isBlocked)

        vm.toggleApp("com.example.social")
        assertTrue(vm.uiState.value.apps.single().isBlocked)
        assertTrue(repo.observeAllPolicies().first().single().isBlocked)

        vm.selectScheduleMode(BlockScheduleMode.DailyWindow)
        assertEquals(BlockScheduleMode.DailyWindow, vm.uiState.value.scheduleMode)
        assertEquals(
            BlockScheduleType.DAILY_WINDOW,
            repo.observeAllPolicies().first().single().scheduleType,
        )

        collectJob.cancel()
    }
}
