package com.example.dailyzen.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Details
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.dailyzen.ui.components.BottomNavDestination
import java.net.URLEncoder

object DailyZenRoute {
    const val Home = "home"
    const val Analytics = "analytics"
    const val Focus = "focus"
    const val SessionComplete = "session_complete/{sessionId}/{elapsedSeconds}/{modeLabel}/{tagLabel}"
    const val Journal = "journal"
    const val Write = "write?prompt={prompt}&entryId={entryId}"
    const val Reflection = "reflection/{period}"
    const val Timeline = "timeline"
    const val MoodTrends = "mood_trends"
    const val Habits = "habits"
    const val Tasks = "tasks"
    const val AppBlocklist = "app_blocklist"
    const val Settings = "settings"
    const val Welcome = "welcome"

    fun sessionComplete(
        sessionId: Long,
        elapsedSeconds: Int,
        modeLabel: String,
        tagLabel: String,
    ): String {
        val encodedMode = URLEncoder.encode(modeLabel, "UTF-8").replace("+", "%20")
        val encodedTag = URLEncoder.encode(tagLabel, "UTF-8").replace("+", "%20")
        return "session_complete/$sessionId/$elapsedSeconds/$encodedMode/$encodedTag"
    }

    fun write(prompt: String? = null, entryId: Long = 0L): String {
        val encodedPrompt = if (prompt.isNullOrBlank()) {
            ""
        } else {
            URLEncoder.encode(prompt, "UTF-8").replace("+", "%20")
        }
        return "write?prompt=$encodedPrompt&entryId=$entryId"
    }

    fun reflection(period: String): String = "reflection/$period"

    val bottomBarRoutes = setOf(
        Home,
        Analytics,
        Focus,
        Journal,
        Settings,
        Timeline,
        MoodTrends,
        Habits,
        Tasks,
        AppBlocklist,
    )

    fun toBottomNavDestination(route: String?): BottomNavDestination? = when (route) {
        Home -> BottomNavDestination.Home
        Analytics -> BottomNavDestination.Analytics
        Focus -> BottomNavDestination.Focus
        Journal -> BottomNavDestination.Journal
        Settings -> BottomNavDestination.Settings
        else -> null
    }

    fun fromBottomNavDestination(destination: BottomNavDestination): String = when (destination) {
        BottomNavDestination.Home -> Home
        BottomNavDestination.Analytics -> Analytics
        BottomNavDestination.Focus -> Focus
        BottomNavDestination.Journal -> Journal
        BottomNavDestination.Settings -> Settings
    }
}

// Legacy Screen sealed class preserved for any unedited references
sealed class Screen(
    val route: String,
    val title: String = "Not Applicable",
    val icon: ImageVector
) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Analytics : Screen("analytics", "Analytics", Icons.Default.Analytics)
    object Daily : Screen("Daily", "Daily", Icons.Filled.Today)
    object Settings : Screen("Setting", "Settings", Icons.Filled.Settings)
    object Pomodoro : Screen("pomodoro", "Pomodoro", Icons.Filled.Timer)
    object Details : Screen("Details/{habitId}", "Details", Icons.Filled.Details) {
        fun passId(habitId: Int): String = "Details/$habitId"
    }
    object Journal : Screen("Journal", "Journal", Icons.Filled.Book)
    object JournalDaily : Screen("journal/{journalId}", "journal", Icons.Filled.Book) {
        fun passId(journalId: Int): String = "journal/$journalId"
    }
    object DetailsH : Screen("DetailsH/{dailyId}", "DetailsH", Icons.Filled.Details) {
        fun passId(dailyId: Int): String = "DetailsH/$dailyId"
    }
}
