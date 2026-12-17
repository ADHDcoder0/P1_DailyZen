package com.example.dailyzen.feature.analytics.ui

import androidx.compose.runtime.Immutable
import com.example.dailyzen.ui.components.HeatmapCell
import com.example.dailyzen.ui.components.HeatmapMode

enum class AnalyticsTab(val label: String) {
    Overview("Overview"),
    Patterns("Patterns"),
    Correlations("Correlations"),
    Wellbeing("Wellbeing"),
}

enum class AnalyticsRange(val label: String) {
    Day("Day"),
    Week("Week"),
    Month("Month"),
    Year("Year"),
}

@Immutable
data class CorrelationSeries(
    val title: String,
    val points: List<Pair<Float, Float>> = emptyList(),
) {
    val hasEnoughData: Boolean
        get() = points.size >= 14 &&
            points.map { it.first }.toSet().size >= 2 &&
            points.map { it.second }.toSet().size >= 2
}

@Immutable
data class WellbeingIndicator(
    val title: String,
    val status: String,
    val description: String,
)

@Immutable
data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTab: AnalyticsTab = AnalyticsTab.Overview,
    val selectedRange: AnalyticsRange = AnalyticsRange.Year,
    val year: Int = 2026,
    val focusHours: Float? = null,
    val avgMood: Float? = null,
    val habitConsistencyPct: Int? = null,
    val journalEntriesCount: Int? = null,
    val focusSessionsCount: Int? = null,
    val activeDaysCount: Int = 0,
    val yearActiveDaysCount: Int = 0,
    val heatmapMode: HeatmapMode = HeatmapMode.Focus,
    val heatmapCells: List<HeatmapCell> = emptyList(),
    val selectedDayCell: HeatmapCell? = null,
    val monthlyFocusHours: List<Float> = List(12) { 0f },
    val patternNotes: List<String> = emptyList(),
    val correlations: List<CorrelationSeries> = listOf(
        CorrelationSeries("Focus duration vs. mood"),
        CorrelationSeries("Habits completed vs. mood"),
    ),
    val wellbeingIndicators: List<WellbeingIndicator> = emptyList(),
)
