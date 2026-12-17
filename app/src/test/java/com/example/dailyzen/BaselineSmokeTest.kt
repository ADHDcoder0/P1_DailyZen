package com.example.dailyzen

import com.example.dailyzen.data.model.DailyList
import com.example.dailyzen.data.model.JournalList
import com.example.dailyzen.data.model.habitList
import com.example.dailyzen.navigation.Screen
import com.example.dailyzen.ui.components.formateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BaselineSmokeTest {

    @Test
    fun allScreenRoutesAreNonBlankAndUnique() {
        val routes = listOf(
            Screen.Home.route,
            Screen.Analytics.route,
            Screen.Daily.route,
            Screen.Settings.route,
            Screen.Pomodoro.route,
            Screen.Details.route,
            Screen.Journal.route,
            Screen.JournalDaily.route,
            Screen.DetailsH.route
        )
        assertTrue(routes.all { it.isNotBlank() })
        assertEquals(routes.size, routes.toSet().size)
        assertEquals("Daily", Screen.Daily.route)
    }

    @Test
    fun prototypeHabitListHasValidEntriesAndNoPlaceholders() {
        assertTrue(habitList.isNotEmpty())
        assertEquals(habitList.size, habitList.map { it.id }.toSet().size)
        assertTrue(habitList.all { it.percent in 0f..1f && it.Max > 0 })
        val titles = habitList.map { it.title }.toSet()
        assertFalse(titles.contains("Murder"))
        assertFalse(titles.contains("Human"))
    }

    @Test
    fun prototypeDailyAndJournalListsAreValid() {
        assertTrue(DailyList.isNotEmpty())
        assertEquals(DailyList.size, DailyList.map { it.id }.toSet().size)
        assertTrue(DailyList.all { it.percent in 0f..1f && it.Max > 0 })

        assertTrue(JournalList.isNotEmpty())
        assertEquals(JournalList.size, JournalList.map { it.id }.toSet().size)
    }

    @Test
    fun timerFormattingProducesExpectedClockText() {
        assertEquals("00:25:00", formateTime(1_500_000L))
        assertEquals("00:00:00", formateTime(0L))
    }
}
