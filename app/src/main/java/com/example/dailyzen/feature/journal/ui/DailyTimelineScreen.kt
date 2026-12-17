package com.example.dailyzen.feature.journal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class TimelineRange(val label: String) {
    Day("Day"),
    Week("Week"),
    Month("Month"),
}

enum class TimelineKind(val label: String) {
    Focus("Focus"),
    Mood("Mood"),
    Journal("Journal"),
    Habit("Habit"),
    Breathing("Breathing"),
    Reflection("Reflection"),
    Task("Task"),
}

@Immutable
data class TimelineEntryUiItem(
    val id: String,
    val kind: TimelineKind,
    val title: String,
    val detail: String? = null,
    val timeLabel: String,
    val mood: MoodLevel? = null,
)

@Immutable
data class DailyTimelineUiState(
    val range: TimelineRange = TimelineRange.Day,
    val periodLabel: String = "Today",
    val entries: List<TimelineEntryUiItem> = emptyList(),
)

@Composable
fun DailyTimelineScreen(
    uiState: DailyTimelineUiState,
    onSelectRange: (TimelineRange) -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(
        modifier = modifier,
        isEditorial = true,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = DailyZenSpacing.screenHorizontal,
                end = DailyZenSpacing.screenHorizontal,
                top = DailyZenSpacing.sm,
                bottom = DailyZenSpacing.bottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                        )
                    }
                    Text(
                        text = "Daily timeline",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                    )
                }
            }

            item {
                SegmentedTabBar(
                    items = TimelineRange.entries,
                    selectedItem = uiState.range,
                    onSelect = onSelectRange,
                    labelProvider = { it.label },
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.segmentSelectedFill)
                            .border(DailyZenSpacing.hairline, colors.hairline, CircleShape)
                            .clickable(onClick = onPreviousPeriod),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Previous",
                            tint = colors.textPrimary,
                        )
                    }
                    Text(
                        text = uiState.periodLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.segmentSelectedFill)
                            .border(DailyZenSpacing.hairline, colors.hairline, CircleShape)
                            .clickable(onClick = onNextPeriod),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = colors.textPrimary,
                        )
                    }
                }
            }

            if (uiState.entries.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = DailyZenSpacing.xxxl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "No activity recorded",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Focus sessions, mood check-ins, habits, and journal entries will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
            } else {
                items(uiState.entries, key = { it.id }) { item ->
                    val icon = when (item.kind) {
                        TimelineKind.Focus -> Icons.Outlined.Timer
                        TimelineKind.Mood -> Icons.Outlined.SentimentSatisfied
                        TimelineKind.Journal -> Icons.Outlined.Edit
                        TimelineKind.Habit, TimelineKind.Task -> Icons.Outlined.Check
                        TimelineKind.Breathing -> Icons.Outlined.Air
                        TimelineKind.Reflection -> Icons.Outlined.WbSunny
                    }
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DailyZenSpacing.panelPadding),
                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = colors.primaryHighlight,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = item.kind.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.primaryHighlight,
                                    )
                                }
                                Text(
                                    text = item.timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                            )
                            if (!item.detail.isNullOrBlank()) {
                                Text(
                                    text = item.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (item.mood != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DailyZenRadii.pill))
                                        .background(colors.surfaceSecondary)
                                        .padding(
                                            horizontal = DailyZenSpacing.xs,
                                            vertical = DailyZenSpacing.xxs,
                                        ),
                                ) {
                                    Text(
                                        text = item.mood.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DailyTimelineEmptyPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyTimelineScreen(
            uiState = DailyTimelineUiState(periodLabel = "Wednesday, Dec 16"),
            onSelectRange = {},
            onPreviousPeriod = {},
            onNextPeriod = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DailyTimelinePopulatedPreview() {
    DailyZenTheme(reducedMotion = true) {
        var range by remember { mutableStateOf(TimelineRange.Day) }
        DailyTimelineScreen(
            uiState = DailyTimelineUiState(
                range = range,
                periodLabel = "Wednesday, Dec 16",
                entries = listOf(
                    TimelineEntryUiItem(
                        id = "1",
                        kind = TimelineKind.Focus,
                        title = "Studying",
                        detail = "25 min",
                        timeLabel = "9:15 AM",
                        mood = MoodLevel.Good,
                    ),
                    TimelineEntryUiItem(
                        id = "2",
                        kind = TimelineKind.Reflection,
                        title = "Morning preparation",
                        detail = "Give myself an uninterrupted hour to read.",
                        timeLabel = "7:40 AM",
                    ),
                ),
            ),
            onSelectRange = { range = it },
            onPreviousPeriod = {},
            onNextPeriod = {},
            onBack = {},
        )
    }
}
