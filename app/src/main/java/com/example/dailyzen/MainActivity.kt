package com.example.dailyzen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.dailyzen.navigation.DailyZenRoute
import com.example.dailyzen.navigation.SetupNavGraph
import com.example.dailyzen.ui.components.BottomNavDestination
import com.example.dailyzen.ui.components.FloatingBottomBar
import com.example.dailyzen.ui.theme.DailyZenTheme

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
) {
    DailyZenTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val showBottomBar = currentRoute == null || currentRoute in DailyZenRoute.bottomBarRoutes
        val activeDestination = DailyZenRoute.toBottomNavDestination(currentRoute)
            ?: BottomNavDestination.Home

        Box(modifier = Modifier.fillMaxSize()) {
            SetupNavGraph(navController = navController)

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
    DailyZenAppShell()
}
