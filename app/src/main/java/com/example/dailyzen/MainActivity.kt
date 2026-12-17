package com.example.dailyzen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.dailyzen.navigation.DailyZenRoute
import com.example.dailyzen.navigation.SetupNavGraph
import com.example.dailyzen.ui.components.BottomNavDestination
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.FloatingBottomBar
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.rememberSystemReducedMotion
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailyZenAppShell()
        }
    }
}

@Composable
fun DailyZenAppShell(
    isFocusRunning: Boolean = false,
    shellViewModel: AppShellViewModel = hiltViewModel(),
) {
    val shellState by shellViewModel.uiState.collectAsState()
    val reduceMotion = shellState.reduceMotion || rememberSystemReducedMotion()

    if (!shellState.isReady) {
        DailyZenTheme(
            reducedMotion = reduceMotion,
            plainBackground = shellState.plainBackground,
        ) {
            DailyZenBackground {}
        }
    } else {
        val initialStartDestination = remember {
            if (shellState.onboardingCompleted) DailyZenRoute.Home else DailyZenRoute.Welcome
        }
        DailyZenAppShellContent(
            startDestination = initialStartDestination,
            reduceMotion = reduceMotion,
            plainBackground = shellState.plainBackground,
            isFocusRunning = isFocusRunning,
        )
    }
}

@Composable
fun DailyZenAppShellContent(
    startDestination: String = DailyZenRoute.Home,
    reduceMotion: Boolean = rememberSystemReducedMotion(),
    plainBackground: Boolean = false,
    isFocusRunning: Boolean = false,
) {
    DailyZenTheme(
        reducedMotion = reduceMotion,
        plainBackground = plainBackground,
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val showBottomBar = currentRoute in DailyZenRoute.bottomBarRoutes
        val activeDestination = DailyZenRoute.toBottomNavDestination(currentRoute)
            ?: BottomNavDestination.Home

        Box(modifier = Modifier.fillMaxSize()) {
            SetupNavGraph(
                navController = navController,
                startDestination = startDestination,
            )

            if (showBottomBar) {
                FloatingBottomBar(
                    currentDestination = activeDestination,
                    isFocusRunning = isFocusRunning,
                    onSelect = { destination ->
                        val targetRoute = DailyZenRoute.fromBottomNavDestination(destination)
                        if (currentRoute != targetRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DailyZenAppShellPreview() {
    DailyZenAppShellContent(
        reduceMotion = true,
    )
}
