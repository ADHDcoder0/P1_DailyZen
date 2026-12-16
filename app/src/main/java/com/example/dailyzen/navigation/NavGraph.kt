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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dailyzen.ui.components.DailyZenBackground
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
            RouteStubScreen(title = "Home", showAmbientGlow = true)
        }
        composable(DailyZenRoute.Analytics) {
            RouteStubScreen(title = "Analytics")
        }
        composable(DailyZenRoute.Focus) {
            RouteStubScreen(title = "Focus", showAmbientGlow = true)
        }
        composable(
            route = DailyZenRoute.SessionComplete,
            arguments = listOf(
                navArgument("elapsedSeconds") { type = NavType.IntType },
                navArgument("modeLabel") { type = NavType.StringType },
            ),
        ) {
            RouteStubScreen(
                title = "Session Complete",
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Journal) {
            RouteStubScreen(title = "Journal", isEditorial = true)
        }
        composable(
            route = DailyZenRoute.Write,
            arguments = listOf(
                navArgument("prompt") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) {
            RouteStubScreen(
                title = "Write",
                isEditorial = true,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = DailyZenRoute.Reflection,
            arguments = listOf(navArgument("period") { type = NavType.StringType }),
        ) {
            RouteStubScreen(
                title = "Reflection",
                isEditorial = true,
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.Timeline) {
            RouteStubScreen(
                title = "Daily Timeline",
                onBack = { navController.popBackStack() },
            )
        }
        composable(DailyZenRoute.MoodTrends) {
            RouteStubScreen(
                title = "Mood Trends",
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
