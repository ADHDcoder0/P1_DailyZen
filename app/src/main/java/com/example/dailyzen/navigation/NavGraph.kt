package com.example.dailyzen.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dailyzen.feature.analytics.ui.AnalyticsScreen
import com.example.dailyzen.feature.analytics.ui.AnalyticsViewModel
import com.example.dailyzen.feature.analytics.ui.MoodTrendsScreen
import com.example.dailyzen.feature.analytics.ui.MoodTrendsViewModel
import com.example.dailyzen.feature.appblocking.ui.AppBlocklistScreen
import com.example.dailyzen.feature.appblocking.ui.AppBlocklistViewModel
import com.example.dailyzen.feature.focus.ui.FocusScreen
import com.example.dailyzen.feature.focus.ui.FocusViewModel
import com.example.dailyzen.feature.focus.ui.SessionCompleteScreen
import com.example.dailyzen.feature.focus.ui.SessionCompleteViewModel
import com.example.dailyzen.feature.habits.ui.HabitsScreen
import com.example.dailyzen.feature.habits.ui.HabitsViewModel
import com.example.dailyzen.feature.home.ui.HomeScreen
import com.example.dailyzen.feature.home.ui.HomeViewModel
import com.example.dailyzen.feature.journal.ui.DailyTimelineScreen
import com.example.dailyzen.feature.journal.ui.DailyTimelineViewModel
import com.example.dailyzen.feature.journal.ui.JournalListScreen
import com.example.dailyzen.feature.journal.ui.JournalTab
import com.example.dailyzen.feature.journal.ui.JournalViewModel
import com.example.dailyzen.feature.journal.ui.ReflectionScreen
import com.example.dailyzen.feature.journal.ui.ReflectionViewModel
import com.example.dailyzen.feature.journal.ui.WriteJournalScreen
import com.example.dailyzen.feature.journal.ui.WriteJournalViewModel
import com.example.dailyzen.feature.onboarding.ui.WelcomeScreen
import com.example.dailyzen.feature.onboarding.ui.WelcomeViewModel
import com.example.dailyzen.feature.settings.ui.SettingsScreen
import com.example.dailyzen.feature.settings.ui.SettingsViewModel
import com.example.dailyzen.feature.todo.ui.TasksScreen
import com.example.dailyzen.feature.todo.ui.TasksViewModel
import com.example.dailyzen.ui.components.ReflectionPeriod
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Composable
fun SetupNavGraph(
    navController: NavHostController,
    startDestination: String = DailyZenRoute.Home,
) {
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val navDuration = DailyZenMotion.duration(DailyZenMotion.navigationMs, reducedMotion)

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(animationSpec = tween(navDuration)) +
                slideInVertically(
                    animationSpec = tween(navDuration),
                    initialOffsetY = { if (reducedMotion) 0 else it / 24 },
                )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(navDuration))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(navDuration))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(navDuration))
        },
    ) {
        composable(DailyZenRoute.Home) {
            val vm: HomeViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            HomeScreen(
                uiState = state,
                onSelectDay = vm::selectDay,
                onOpenTimeline = { navController.navigate(DailyZenRoute.Timeline) },
                onOpenMoodCheckIn = vm::openMoodSheet,
                onDismissMoodSheet = vm::dismissMoodSheet,
                onSelectCheckInMood = vm::setCheckInMood,
                onChangeCheckInNote = vm::setCheckInNote,
                onSaveMoodCheckIn = vm::saveMoodCheckIn,
                onOpenReflection = { period ->
                    val name = if (period == ReflectionPeriod.Morning) "Morning" else "Evening"
                    navController.navigate(DailyZenRoute.reflection(name))
                },
                onOpenJournalPrompt = { prompt ->
                    navController.navigate(DailyZenRoute.write(prompt))
                },
                onOpenFocus = { navController.navigate(DailyZenRoute.Focus) },
                onToggleHabit = vm::toggleHabit,
                onOpenHabits = { navController.navigate(DailyZenRoute.Habits) },
                onToggleTask = vm::toggleTask,
                onOpenTasks = { navController.navigate(DailyZenRoute.Tasks) },
            )
        }
        composable(DailyZenRoute.Analytics) {
            val vm: AnalyticsViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            AnalyticsScreen(
                uiState = state,
                onSelectTab = vm::selectTab,
                onSelectRange = vm::selectRange,
                onPreviousYear = vm::previousYear,
                onNextYear = vm::nextYear,
                onSelectHeatmapMode = vm::selectHeatmapMode,
                onSelectDayCell = vm::selectDayCell,
                onDismissDaySheet = vm::dismissDaySheet,
                onOpenTimeline = { navController.navigate(DailyZenRoute.Timeline) },
                onOpenMoodTrends = { navController.navigate(DailyZenRoute.MoodTrends) },
            )
        }
        composable(DailyZenRoute.Focus) {
            val vm: FocusViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            val completedSession = state.completedSession
            LaunchedEffect(completedSession) {
                if (completedSession != null) {
                    vm.consumeCompletion()
                    navController.navigate(
                        DailyZenRoute.sessionComplete(
                            sessionId = completedSession.sessionId,
                            elapsedSeconds = completedSession.elapsedSeconds,
                            modeLabel = completedSession.modeLabel,
                            tagLabel = completedSession.tagLabel,
                        )
                    )
                }
            }
            FocusScreen(
                uiState = state,
                onSelectMode = vm::selectMode,
                onSelectDuration = vm::selectDuration,
                onSelectTag = vm::selectTag,
                onToggleStartPause = vm::toggleStartPause,
                onRequestStop = vm::requestStop,
                onDismissStopSheet = vm::dismissStopSheet,
                onConfirmStopAndReset = vm::confirmStopAndReset,
                onCompleteEarly = vm::completeEarly,
                onOpenBlocklist = { navController.navigate(DailyZenRoute.AppBlocklist) },
            )
        }
        composable(
            route = DailyZenRoute.SessionComplete,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.LongType },
                navArgument("elapsedSeconds") { type = NavType.IntType },
                navArgument("modeLabel") { type = NavType.StringType },
                navArgument("tagLabel") { type = NavType.StringType },
            ),
        ) {
            val vm: SessionCompleteViewModel = hiltViewModel()
            val summaryState by vm.uiState.collectAsState()
            SessionCompleteScreen(
                uiState = summaryState,
                onSelectMood = vm::selectMood,
                onSaveAndShowSummary = vm::saveAndShowSummary,
                onFinish = {
                    navController.navigate(DailyZenRoute.Home) {
                        popUpTo(DailyZenRoute.Home) { inclusive = true }
                    }
                },
                onStartAnother = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Journal) {
            val vm: JournalViewModel = hiltViewModel()
            val state by vm.listState.collectAsState()
            JournalListScreen(
                uiState = state,
                onSelectTab = { tab ->
                    if (tab == JournalTab.Timeline) {
                        navController.navigate(DailyZenRoute.Timeline)
                    } else {
                        vm.selectTab(tab)
                    }
                },
                onToggleSearch = vm::toggleSearch,
                onSearchQueryChange = vm::updateSearchQuery,
                onNewEntry = {
                    navController.navigate(DailyZenRoute.write())
                },
                onOpenEntry = { entry ->
                    navController.navigate(
                        DailyZenRoute.write(entryId = entry.id.toLongOrNull() ?: 0L)
                    )
                },
            )
        }
        composable(
            route = DailyZenRoute.Write,
            arguments = listOf(
                navArgument("prompt") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("entryId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) {
            val vm: WriteJournalViewModel = hiltViewModel()
            val writeState by vm.uiState.collectAsState()
            LaunchedEffect(writeState.isSaved) {
                if (writeState.isSaved) {
                    navController.popBackStack()
                }
            }
            WriteJournalScreen(
                uiState = writeState,
                onTitleChange = vm::updateTitle,
                onBodyChange = vm::updateBody,
                onSelectMood = vm::updateMood,
                onSave = vm::saveEntry,
                onDiscard = { navController.popBackStack() },
                onAddImageUri = vm::addImageUri,
                onRemoveImageUri = vm::removeImageUri,
                onDelete = vm::deleteEntry,
            )
        }
        composable(
            route = DailyZenRoute.Reflection,
            arguments = listOf(navArgument("period") { type = NavType.StringType }),
        ) {
            val vm: ReflectionViewModel = hiltViewModel()
            val refState by vm.uiState.collectAsState()
            LaunchedEffect(refState.isCompleted) {
                if (refState.isCompleted) {
                    navController.popBackStack()
                }
            }
            ReflectionScreen(
                uiState = refState,
                onAnswerChange = vm::updateAnswer,
                onSelectMood = vm::setMood,
                onPrevious = vm::previousStep,
                onNext = vm::nextStep,
                onClose = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Timeline) {
            val vm: DailyTimelineViewModel = hiltViewModel()
            val timelineState by vm.uiState.collectAsState()
            DailyTimelineScreen(
                uiState = timelineState,
                onSelectRange = vm::selectRange,
                onPreviousPeriod = vm::previousPeriod,
                onNextPeriod = vm::nextPeriod,
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.MoodTrends) {
            val vm: MoodTrendsViewModel = hiltViewModel()
            val moodTrendsState by vm.uiState.collectAsState()
            MoodTrendsScreen(
                uiState = moodTrendsState,
                onPreviousYear = vm::previousYear,
                onNextYear = vm::nextYear,
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Habits) {
            val vm: HabitsViewModel = hiltViewModel()
            val habitsState by vm.uiState.collectAsState()
            HabitsScreen(
                uiState = habitsState,
                onBack = { navController.popBackStack() },
                onOpenHabit = vm::openHabit,
                onCloseDetail = vm::closeDetail,
                onNewHabit = vm::newHabit,
                onEditHabit = vm::editHabit,
                onDraftTitleChange = vm::updateDraftTitle,
                onToggleDraftDay = vm::toggleDraftDay,
                onSaveHabit = vm::saveHabit,
                onDeleteHabit = vm::deleteHabit,
                onDismissEditor = vm::dismissEditor,
                onToggleToday = vm::toggleToday,
            )
        }
        composable(DailyZenRoute.Tasks) {
            val vm: TasksViewModel = hiltViewModel()
            val tasksState by vm.uiState.collectAsState()
            TasksScreen(
                uiState = tasksState,
                onBack = { navController.popBackStack() },
                onToggleTask = vm::toggleTask,
                onDeleteTask = vm::deleteTask,
                onNewTask = vm::newTask,
                onDraftTitleChange = vm::updateDraftTitle,
                onDraftPriorityChange = vm::updateDraftPriority,
                onSaveTask = vm::saveTask,
                onDismissEditor = vm::dismissEditor,
                onEditTask = vm::editTask,
                onDraftDueDateChange = vm::updateDraftDueDate,
            )
        }
        composable(DailyZenRoute.AppBlocklist) {
            val vm: AppBlocklistViewModel = hiltViewModel()
            val blockState by vm.uiState.collectAsState()
            AppBlocklistScreen(
                uiState = blockState,
                onBack = { navController.popBackStack() },
                onSelectScheduleMode = vm::selectScheduleMode,
                onRequestUsageAccess = {},
                onRequestOverlayPermission = {},
                onToggleApp = vm::toggleApp,
            )
        }
        composable(DailyZenRoute.Settings) {
            val vm: SettingsViewModel = hiltViewModel()
            val settingsState by vm.uiState.collectAsState()
            SettingsScreen(
                uiState = settingsState,
                onNameChange = vm::updateName,
                onGoalMinutesChange = vm::updateGoalMinutes,
                onToggleDnd = vm::toggleDnd,
                onToggleReminders = vm::toggleReminders,
                onToggleReduceMotion = vm::toggleReduceMotion,
                onTogglePlainBackground = vm::togglePlainBackground,
                onOpenBlocklist = { navController.navigate(DailyZenRoute.AppBlocklist) },
                onOpenOnboarding = { navController.navigate(DailyZenRoute.Welcome) },
            )
        }
        composable(DailyZenRoute.Welcome) {
            val vm: WelcomeViewModel = hiltViewModel()
            val welcomeState by vm.uiState.collectAsState()
            LaunchedEffect(welcomeState.isFinished) {
                if (welcomeState.isFinished) {
                    vm.consumeFinished()
                    navController.navigate(DailyZenRoute.Home) {
                        popUpTo(DailyZenRoute.Welcome) { inclusive = true }
                    }
                }
            }
            WelcomeScreen(
                uiState = welcomeState,
                onNameChange = vm::updateName,
                onGoalChange = vm::updateGoal,
                onToggleHabit = vm::toggleHabit,
                onTimerMinutesChange = vm::updateTimerMinutes,
                onToggleReminder = vm::toggleReminder,
                onPrevious = vm::previousStep,
                onNext = vm::nextStep,
                onFinish = vm::finishOnboarding,
            )
        }
    }
}
