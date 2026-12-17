package com.example.dailyzen

import com.example.dailyzen.navigation.DailyZenRoute
import com.example.dailyzen.ui.components.formatTimerSeconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BaselineSmokeTest {

    @Test
    fun allReleaseRoutesAreNonBlankAndUnique() {
        val routes = listOf(
            DailyZenRoute.Home,
            DailyZenRoute.Analytics,
            DailyZenRoute.Focus,
            DailyZenRoute.SessionComplete,
            DailyZenRoute.Journal,
            DailyZenRoute.Write,
            DailyZenRoute.Reflection,
            DailyZenRoute.Timeline,
            DailyZenRoute.MoodTrends,
            DailyZenRoute.Habits,
            DailyZenRoute.Tasks,
            DailyZenRoute.AppBlocklist,
            DailyZenRoute.Settings,
            DailyZenRoute.Welcome,
        )
        assertTrue(routes.all { it.isNotBlank() })
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun routeBuildersProduceExpectedPaths() {
        assertEquals(
            "session_complete/42/1500/Focus/Personal%20work",
            DailyZenRoute.sessionComplete(42L, 1500, "Focus", "Personal work"),
        )
        assertEquals("write?prompt=&entryId=0", DailyZenRoute.write())
        assertEquals("write?prompt=Calm&entryId=7", DailyZenRoute.write("Calm", 7L))
        assertEquals("reflection/Morning", DailyZenRoute.reflection("Morning"))
    }

    @Test
    fun timerFormattingProducesExpectedClockText() {
        assertEquals("25:00", formatTimerSeconds(1500))
        assertEquals("00:00", formatTimerSeconds(0))
        assertEquals("00:00", formatTimerSeconds(-5))
    }
}
