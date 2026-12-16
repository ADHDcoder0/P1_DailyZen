package com.example.dailyzen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.ActivityHeatmap
import com.example.dailyzen.ui.components.BottomNavDestination
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.DateSelector
import com.example.dailyzen.ui.components.FloatingBottomBar
import com.example.dailyzen.ui.components.FocusTimerRing
import com.example.dailyzen.ui.components.GlassSurface
import com.example.dailyzen.ui.components.GradientProgressBar
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.HeatmapCell
import com.example.dailyzen.ui.components.HeatmapMode
import com.example.dailyzen.ui.components.InsightMetricCard
import com.example.dailyzen.ui.components.JournalEntryCard
import com.example.dailyzen.ui.components.MetricTrend
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.MoodSelector
import com.example.dailyzen.ui.components.ReflectionCard
import com.example.dailyzen.ui.components.ReflectionPeriod
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.components.buildWeekDays
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Composable
fun ComponentGalleryScreen(modifier: Modifier = Modifier) {
    val colors = DailyZenThemeTokens.colors

    var navDestination by remember { mutableStateOf(BottomNavDestination.Home) }
    var focusTab by remember { mutableStateOf("Focus") }
    var selectedMood by remember { mutableStateOf<MoodLevel?>(MoodLevel.Good) }
    val weekDays = remember { buildWeekDays() }
    var selectedDayIndex by remember { mutableIntStateOf(2) }
    var heatmapMode by remember { mutableStateOf(HeatmapMode.Focus) }
    var selectedHeatmapCellId by remember { mutableStateOf<String?>("cell-10") }

    val sampleHeatmapCells = remember(heatmapMode) {
        List(10 * 7) { idx ->
            val level = when {
                idx % 6 == 0 -> 0
                heatmapMode == HeatmapMode.Mood -> (idx % 5) + 1
                else -> (idx % 4) + 1
            }
            HeatmapCell(
                id = "cell-$idx",
                dateLabel = "Day ${idx + 1}",
                level = level,
                summary = if (level == 0) "No activity" else "Level $level",
            )
        }
    }

    DailyZenBackground(
        modifier = modifier,
        showAmbientGlow = true,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = DailyZenSpacing.screenHorizontal,
                end = DailyZenSpacing.screenHorizontal,
                top = DailyZenSpacing.xl,
                bottom = DailyZenSpacing.bottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sectionGap),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xxs)) {
                    Text(
                        text = "DailyZen Design System",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Release 1 Component Gallery & States",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }

            // 1. Color tokens & Surfaces
            item {
                GallerySection(title = "1. Tokens & Surfaces") {
                    Row(horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs)) {
                        listOf(
                            colors.backgroundElevated,
                            colors.surface,
                            colors.primary,
                            colors.primaryHighlight,
                            colors.accentAqua,
                            colors.success,
                            colors.warning,
                            colors.error,
                        ).forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "GlassSurface — API 31+ blur / opaque fallback",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                        )
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                        ) {
                            Text(
                                text = "GradientSurface + GradientProgressBar",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            GradientProgressBar(progress = 0.65f)
                        }
                    }
                }
            }

            // 2. FocusTimerRing states
            item {
                GallerySection(title = "2. FocusTimerRing (Active / Paused / Complete)") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                    ) {
                        FocusTimerRing(
                            remainingSeconds = 1125,
                            totalSeconds = 1500,
                            label = "Focus",
                            size = 240.dp,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                        ) {
                            FocusTimerRing(
                                remainingSeconds = 420,
                                totalSeconds = 1500,
                                label = "Paused",
                                isPaused = true,
                                size = 150.dp,
                            )
                            FocusTimerRing(
                                remainingSeconds = 0,
                                totalSeconds = 1500,
                                label = "Complete",
                                size = 150.dp,
                            )
                        }
                    }
                }
            }

            // 3. SegmentedTabBar states
            item {
                GallerySection(title = "3. SegmentedTabBar (Interactive & Disabled)") {
                    SegmentedTabBar(
                        items = listOf("Focus", "Short break", "Long break"),
                        selectedItem = focusTab,
                        onSelect = { focusTab = it },
                        labelProvider = { it },
                    )
                    Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                    SegmentedTabBar(
                        items = listOf("Overview", "Patterns", "Correlations", "Wellbeing"),
                        selectedItem = "Overview",
                        onSelect = {},
                        labelProvider = { it },
                        enabled = false,
                    )
                }
            }

            // 4. MoodSelector states
            item {
                GallerySection(title = "4. MoodSelector (Interactive & Disabled)") {
                    MoodSelector(
                        selectedMood = selectedMood,
                        onSelectMood = { selectedMood = it },
                    )
                    Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                    MoodSelector(
                        selectedMood = null,
                        onSelectMood = {},
                        enabled = false,
                    )
                }
            }

            // 5. DateSelector
            item {
                GallerySection(title = "5. DateSelector") {
                    DateSelector(
                        days = weekDays,
                        selectedIndex = selectedDayIndex,
                        onSelectDay = { idx, _ -> selectedDayIndex = idx },
                    )
                }
            }

            // 6. ReflectionCard
            item {
                GallerySection(title = "6. ReflectionCard (Done & Pending)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                    ) {
                        ReflectionCard(
                            period = ReflectionPeriod.Morning,
                            done = true,
                            onClick = {},
                            modifier = Modifier.weight(1f),
                        )
                        ReflectionCard(
                            period = ReflectionPeriod.Evening,
                            done = false,
                            onClick = {},
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 7. JournalEntryCard
            item {
                GallerySection(title = "7. JournalEntryCard (Editorial, No Glass)") {
                    JournalEntryCard(
                        title = "Quiet morning before work",
                        excerpt = "Locked my phone away for an hour and finished the design notes without rushing.",
                        timeLabel = "8:24 AM",
                        mood = MoodLevel.Good,
                        onClick = {},
                    )
                    Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                    JournalEntryCard(
                        title = "",
                        excerpt = "Untitled fallback without mood badge.",
                        timeLabel = "10:15 PM",
                        mood = null,
                        onClick = {},
                    )
                }
            }

            // 8. InsightMetricCard
            item {
                GallerySection(title = "8. InsightMetricCard (Populated & Empty)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                    ) {
                        InsightMetricCard(
                            title = "Focus time",
                            value = "14.2h",
                            subtitle = "+18% this week",
                            trend = MetricTrend.Positive,
                            icon = Icons.Outlined.Timer,
                            accentColor = colors.focus,
                            modifier = Modifier.weight(1f),
                        )
                        InsightMetricCard(
                            title = "Habits",
                            value = "0%",
                            isEmpty = true,
                            icon = Icons.Outlined.CheckCircle,
                            accentColor = colors.habit,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 9. ActivityHeatmap
            item {
                GallerySection(title = "9. ActivityHeatmap (Modes & Empty State)") {
                    ActivityHeatmap(
                        mode = heatmapMode,
                        cells = sampleHeatmapCells,
                        selectedCellId = selectedHeatmapCellId,
                        onSelectMode = { heatmapMode = it },
                        onSelectCell = { selectedHeatmapCellId = it.id },
                    )
                    Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                    ActivityHeatmap(
                        mode = HeatmapMode.Habits,
                        cells = emptyList(),
                        selectedCellId = null,
                        onSelectMode = {},
                        onSelectCell = {},
                    )
                }
            }
        }

        FloatingBottomBar(
            currentDestination = navDestination,
            onSelect = { navDestination = it },
            isFocusRunning = navDestination == BottomNavDestination.Focus,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun GallerySection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = DailyZenThemeTokens.colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
        content()
    }
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun ComponentGalleryPreview() {
    DailyZenTheme(reducedMotion = true) {
        ComponentGalleryScreen()
    }
}
