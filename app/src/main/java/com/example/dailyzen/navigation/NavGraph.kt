package com.example.dailyzen.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dailyzen.feature.analytics.ui.AnalyticsScreen
import com.example.dailyzen.feature.analytics.ui.AnalyticsViewModel
import com.example.dailyzen.feature.analytics.ui.MoodTrendsScreen
import com.example.dailyzen.feature.analytics.ui.MoodTrendsUiState
import com.example.dailyzen.feature.focus.ui.FocusScreen
import com.example.dailyzen.feature.focus.ui.FocusViewModel
import com.example.dailyzen.feature.focus.ui.SessionCompleteScreen
import com.example.dailyzen.feature.focus.ui.SessionCompleteUiState
import com.example.dailyzen.feature.home.ui.HomeScreen
import com.example.dailyzen.feature.home.ui.HomeViewModel
import com.example.dailyzen.feature.journal.ui.DailyTimelineScreen
import com.example.dailyzen.feature.journal.ui.DailyTimelineUiState
import com.example.dailyzen.feature.journal.ui.JournalListScreen
import com.example.dailyzen.feature.journal.ui.JournalTab
import com.example.dailyzen.feature.journal.ui.JournalViewModel
import com.example.dailyzen.feature.journal.ui.ReflectionScreen
import com.example.dailyzen.feature.journal.ui.WriteJournalScreen
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.ReflectionPeriod
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Composable
fun SetupNavGraph(
    navController: NavHostController,
    startDestination: String = DailyZenRoute.Home,
) {
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val navDuration = DailyZenMotion.duration(DailyZenMotion.navigationMs, reducedMotion)
    val journalVm: JournalViewModel = viewModel()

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
            val vm: HomeViewModel = viewModel()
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
            val vm: AnalyticsViewModel = viewModel()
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
            val vm: FocusViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            val completedElapsed = state.completedElapsedSeconds
            LaunchedEffect(completedElapsed) {
                if (completedElapsed != null) {
                    vm.consumeCompletion()
                    navController.navigate(
                        DailyZenRoute.sessionComplete(completedElapsed, state.mode.label)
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
                navArgument("elapsedSeconds") { type = NavType.IntType },
                navArgument("modeLabel") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val elapsed = backStackEntry.arguments?.getInt("elapsedSeconds") ?: 0
            val modeLabel = backStackEntry.arguments?.getString("modeLabel") ?: "Focus"
            var summaryState by remember {
                mutableStateOf(
                    SessionCompleteUiState(
                        elapsedSeconds = elapsed,
                        modeLabel = modeLabel,
                    )
                )
            }
            SessionCompleteScreen(
                uiState = summaryState,
                onSelectMood = { summaryState = summaryState.copy(selectedMood = it) },
                onSaveAndShowSummary = { summaryState = summaryState.copy(isSaved = true) },
                onFinish = {
                    navController.navigate(DailyZenRoute.Home) {
                        popUpTo(DailyZenRoute.Home) { inclusive = true }
                    }
                },
                onStartAnother = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Journal) {
            val state by journalVm.listState.collectAsState()
            JournalListScreen(
                uiState = state,
                onSelectTab = { tab ->
                    if (tab == JournalTab.Timeline) {
                        navController.navigate(DailyZenRoute.Timeline)
                    } else {
                        journalVm.selectTab(tab)
                    }
                },
                onToggleSearch = journalVm::toggleSearch,
                onSearchQueryChange = journalVm::updateSearchQuery,
                onNewEntry = {
                    journalVm.prepareNewEntry()
                    navController.navigate(DailyZenRoute.write())
                },
                onOpenEntry = { _ ->
                    navController.navigate(DailyZenRoute.write())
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
            ),
        ) { backStackEntry ->
            val prompt = backStackEntry.arguments?.getString("prompt").orEmpty()
            LaunchedEffect(prompt) {
                if (prompt.isNotBlank()) {
                    journalVm.prepareNewEntry(prompt)
                }
            }
            val writeState by journalVm.writeState.collectAsState()
            LaunchedEffect(writeState.isSaved) {
                if (writeState.isSaved) {
                    navController.popBackStack()
                }
            }
            WriteJournalScreen(
                uiState = writeState,
                onTitleChange = journalVm::updateWriteTitle,
                onBodyChange = journalVm::updateWriteBody,
                onSelectMood = journalVm::updateWriteMood,
                onSave = journalVm::saveEntry,
                onDiscard = { navController.popBackStack() },
            )
        }
        composable(
            route = DailyZenRoute.Reflection,
            arguments = listOf(navArgument("period") { type = NavType.StringType }),
        ) { backStackEntry ->
            val periodArg = backStackEntry.arguments?.getString("period") ?: "Morning"
            LaunchedEffect(periodArg) {
                journalVm.startReflection(isMorning = periodArg.equals("Morning", ignoreCase = true))
            }
            val refState by journalVm.reflectionState.collectAsState()
            LaunchedEffect(refState.isCompleted) {
                if (refState.isCompleted) {
                    navController.popBackStack()
                }
            }
            ReflectionScreen(
                uiState = refState,
                onAnswerChange = journalVm::updateReflectionAnswer,
                onSelectMood = journalVm::setReflectionMood,
                onPrevious = journalVm::previousReflectionStep,
                onNext = journalVm::nextReflectionStep,
                onClose = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Timeline) {
            var timelineState by remember { mutableStateOf(DailyTimelineUiState()) }
            DailyTimelineScreen(
                uiState = timelineState,
                onSelectRange = { timelineState = timelineState.copy(range = it) },
                onPreviousPeriod = {},
                onNextPeriod = {},
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.MoodTrends) {
            var moodTrendsState by remember { mutableStateOf(MoodTrendsUiState()) }
            MoodTrendsScreen(
                uiState = moodTrendsState,
                onPreviousYear = { moodTrendsState = moodTrendsState.copy(year = moodTrendsState.year - 1) },
                onNextYear = { moodTrendsState = moodTrendsState.copy(year = moodTrendsState.year + 1) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Habits) {
            RouteStubScreen(
                title = "Habits",
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Tasks) {
            RouteStubScreen(
                title = "To-do Planner",
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.AppBlocklist) {
            RouteStubScreen(
                title = "App Blocklist",
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Settings) {
            RouteStubScreen(title = "Settings")
        }
        composable(DailyZenRoute.Welcome) {
            RouteStubScreen(title = "Welcome", showAmbientGlow = true)
        }
    }
}

@Composable
private fun RouteStubScreen(
    title: String,
    isEditorial: Boolean = false,
    showAmbientGlow: Boolean = false,
    onBack: (() -> Unit)? = null,
) {
    val colors = DailyZenThemeTokens.colors
    DailyZenBackground(
        isEditorial = isEditorial,
        showAmbientGlow = showAmbientGlow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(DailyZenSpacing.screenHorizontal),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
            )
            if (onBack != null) {
                Button(
                    onClick = onBack,
                    modifier = Modifier.padding(top = DailyZenSpacing.md),
                ) {
                    Text("Back")
                }
            }
        }
    }
}
