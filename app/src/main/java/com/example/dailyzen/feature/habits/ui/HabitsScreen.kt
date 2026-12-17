package com.example.dailyzen.feature.habits.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.InsightMetricCard
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

val HabitWeekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Immutable
data class HabitHistoryDay(
    val dateKey: String,
    val dayLabel: String,
    val completed: Boolean,
)

@Immutable
data class HabitPlannerItem(
    val id: String,
    val title: String,
    val days: List<String> = HabitWeekdays,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val completedToday: Boolean = false,
    val totalCompletedDays: Int = 0,
    val recentHistory: List<HabitHistoryDay> = emptyList(),
)

@Immutable
data class HabitsUiState(
    val habits: List<HabitPlannerItem> = emptyList(),
    val selectedHabit: HabitPlannerItem? = null,
    val showEditorSheet: Boolean = false,
    val editingId: String? = null,
    val draftTitle: String = "",
    val draftDays: List<String> = HabitWeekdays,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitsScreen(
    uiState: HabitsUiState,
    onBack: () -> Unit,
    onOpenHabit: (HabitPlannerItem) -> Unit,
    onCloseDetail: () -> Unit,
    onNewHabit: () -> Unit,
    onEditHabit: (HabitPlannerItem) -> Unit,
    onDraftTitleChange: (String) -> Unit,
    onToggleDraftDay: (String) -> Unit,
    onSaveHabit: () -> Unit,
    onDeleteHabit: (String) -> Unit,
    onDismissEditor: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleToday: (String) -> Unit = {},
) {
    val colors = DailyZenThemeTokens.colors
    val detail = uiState.selectedHabit

    DailyZenBackground(modifier = modifier) {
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (detail != null) onCloseDetail() else onBack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary,
                            )
                        }
                        Text(
                            text = detail?.title ?: "Habits",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary,
                        )
                    }
                    if (detail != null) {
                        TextButton(onClick = { onEditHabit(detail) }) {
                            Text("Edit", color = colors.primaryHighlight)
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DailyZenRadii.pill))
                                .background(
                                    Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                                )
                                .clickable(onClick = onNewHabit)
                                .padding(
                                    horizontal = DailyZenSpacing.md,
                                    vertical = DailyZenSpacing.xs,
                                ),
                            horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xxs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = colors.primaryOnAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "New habit",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryOnAccent,
                            )
                        }
                    }
                }
            }

            if (detail != null) {
                item {
                    Text(
                        text = if (detail.days.size == 7) "Daily" else detail.days.joinToString(" · "),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                    )
                }
                item {
                    GradientSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleToday(detail.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DailyZenSpacing.panelPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (detail.completedToday) "Completed today" else "Mark completed today",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            HabitCheckCircle(done = detail.completedToday)
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                    ) {
                        InsightMetricCard(
                            title = "Current streak",
                            value = "${detail.currentStreak} days",
                            modifier = Modifier.weight(1f),
                        )
                        InsightMetricCard(
                            title = "Longest streak",
                            value = "${detail.longestStreak} days",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (detail.recentHistory.isNotEmpty()) {
                    item {
                        GradientSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(DailyZenSpacing.panelPadding),
                                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Recent 14 days",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = "${detail.totalCompletedDays} total",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textMuted,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    detail.recentHistory.forEach { historyDay ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xxs),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (historyDay.completed) colors.habitDoneFill
                                                        else colors.surfaceSecondary
                                                    )
                                            )
                                            Text(
                                                text = historyDay.dayLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textMuted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    TextButton(
                        onClick = { onDeleteHabit(detail.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(DailyZenSpacing.xs))
                        Text("Delete habit")
                    }
                }
            } else if (uiState.habits.isEmpty()) {
                item {
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DailyZenSpacing.panelPadding),
                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        ) {
                            Text(
                                text = "No habits yet.",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Create small daily or weekly routines to track consistently.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(uiState.habits, key = { it.id }) { habit ->
                    GradientSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenHabit(habit) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DailyZenSpacing.panelPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clickable { onToggleToday(habit.id) }
                                        .padding(DailyZenSpacing.xxs),
                                ) {
                                    HabitCheckCircle(done = habit.completedToday)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = if (habit.days.size == 7) "Daily" else habit.days.joinToString(" · "),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${habit.currentStreak} days",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textMuted,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showEditorSheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissEditor,
                containerColor = colors.backgroundElevated,
                contentColor = colors.textPrimary,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = DailyZenSpacing.lg,
                            vertical = DailyZenSpacing.md,
                        ),
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                ) {
                    Text(
                        text = if (uiState.editingId == null) "New habit" else "Edit habit",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    OutlinedTextField(
                        value = uiState.draftTitle,
                        onValueChange = onDraftTitleChange,
                        label = { Text("Habit name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textSecondary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                    ) {
                        HabitWeekdays.forEach { day ->
                            val selected = day in uiState.draftDays
                            val chipShape = RoundedCornerShape(DailyZenRadii.pill)
                            Box(
                                modifier = Modifier
                                    .clip(chipShape)
                                    .background(if (selected) colors.primaryGlow else colors.segmentSelectedFill)
                                    .border(
                                        DailyZenSpacing.hairline,
                                        if (selected) colors.primaryHighlight else colors.hairline,
                                        chipShape,
                                    )
                                    .clickable { onToggleDraftDay(day) }
                                    .padding(
                                        horizontal = DailyZenSpacing.sm,
                                        vertical = DailyZenSpacing.xs,
                                    ),
                            ) {
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.primaryHighlight else colors.textSecondary,
                                )
                            }
                        }
                    }
                    Button(
                        onClick = onSaveHabit,
                        enabled = uiState.draftTitle.isNotBlank() && uiState.draftDays.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.primaryOnAccent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Save habit")
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                }
            }
        }
    }
}

@Composable
private fun HabitCheckCircle(done: Boolean) {
    val colors = DailyZenThemeTokens.colors
    Box(
        modifier = Modifier
            .size(23.dp)
            .clip(CircleShape)
            .background(if (done) colors.habitDoneFill else Color.Transparent)
            .then(
                if (!done) {
                    Modifier.border(1.5.dp, colors.habitBorder, CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Done",
                tint = colors.habitDoneIcon,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HabitsScreenPreview() {
    DailyZenTheme(reducedMotion = true) {
        var state by remember {
            mutableStateOf(
                HabitsUiState(
                    habits = listOf(
                        HabitPlannerItem("1", "Drink water", currentStreak = 5, longestStreak = 12),
                        HabitPlannerItem("2", "Read 15 minutes", days = listOf("Mon", "Wed", "Fri"), currentStreak = 2, longestStreak = 4),
                    )
                )
            )
        }
        HabitsScreen(
            uiState = state,
            onBack = {},
            onOpenHabit = { state = state.copy(selectedHabit = it) },
            onCloseDetail = { state = state.copy(selectedHabit = null) },
            onNewHabit = { state = state.copy(showEditorSheet = true) },
            onEditHabit = {},
            onDraftTitleChange = {},
            onToggleDraftDay = {},
            onSaveHabit = {},
            onDeleteHabit = {},
            onDismissEditor = { state = state.copy(showEditorSheet = false) },
        )
    }
}
