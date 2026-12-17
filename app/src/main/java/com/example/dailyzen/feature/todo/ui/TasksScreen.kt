package com.example.dailyzen.feature.todo.ui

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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class TaskPriority(val label: String) {
    Low("Low"),
    Normal("Normal"),
    High("High"),
}

@Immutable
data class DueDateOptionUi(
    val dateKey: String?,
    val label: String,
)

@Immutable
data class TodoItemUi(
    val id: String,
    val title: String,
    val priority: TaskPriority = TaskPriority.Normal,
    val done: Boolean = false,
    val dueDate: String? = null,
    val dueDateLabel: String? = null,
)

@Immutable
data class TasksUiState(
    val tasks: List<TodoItemUi> = emptyList(),
    val showEditorSheet: Boolean = false,
    val editingId: String? = null,
    val draftTitle: String = "",
    val draftPriority: TaskPriority = TaskPriority.Normal,
    val draftDueDate: String? = null,
    val dueDateOptions: List<DueDateOptionUi> = emptyList(),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onBack: () -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onNewTask: () -> Unit,
    onDraftTitleChange: (String) -> Unit,
    onDraftPriorityChange: (TaskPriority) -> Unit,
    onSaveTask: () -> Unit,
    onDismissEditor: () -> Unit,
    modifier: Modifier = Modifier,
    onEditTask: (TodoItemUi) -> Unit = {},
    onDraftDueDateChange: (String?) -> Unit = {},
) {
    val colors = DailyZenThemeTokens.colors
    val active = uiState.tasks.filter { !it.done }
    val completed = uiState.tasks.filter { it.done }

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
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary,
                            )
                        }
                        Text(
                            text = "Tasks",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DailyZenRadii.pill))
                            .background(
                                Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                            )
                            .clickable(onClick = onNewTask)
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
                            text = "New task",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryOnAccent,
                        )
                    }
                }
            }

            if (uiState.tasks.isEmpty()) {
                item {
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DailyZenSpacing.panelPadding),
                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        ) {
                            Text(
                                text = "No tasks yet.",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Keep your day calm by listing only what truly matters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(active, key = { it.id }) { task ->
                    TodoRowCard(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task.id) },
                    )
                }

                if (completed.isNotEmpty()) {
                    item {
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = DailyZenSpacing.xs),
                        )
                    }
                    items(completed, key = { it.id }) { task ->
                        TodoRowCard(
                            task = task,
                            onToggle = { onToggleTask(task.id) },
                            onEdit = { onEditTask(task) },
                            onDelete = { onDeleteTask(task.id) },
                        )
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
                        text = if (uiState.editingId == null) "New task" else "Edit task",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    OutlinedTextField(
                        value = uiState.draftTitle,
                        onValueChange = onDraftTitleChange,
                        label = { Text("Task title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Priority",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textSecondary,
                    )
                    SegmentedTabBar(
                        items = TaskPriority.entries,
                        selectedItem = uiState.draftPriority,
                        onSelect = onDraftPriorityChange,
                        labelProvider = { it.label },
                    )
                    if (uiState.dueDateOptions.isNotEmpty()) {
                        Text(
                            text = "Due date",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textSecondary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        ) {
                            uiState.dueDateOptions.forEach { option ->
                                val selected = uiState.draftDueDate == option.dateKey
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
                                        .clickable { onDraftDueDateChange(option.dateKey) }
                                        .padding(
                                            horizontal = DailyZenSpacing.sm,
                                            vertical = DailyZenSpacing.xs,
                                        ),
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) colors.primaryHighlight else colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = onSaveTask,
                        enabled = uiState.draftTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.primaryOnAccent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Save task")
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                }
            }
        }
    }
}

@Composable
private fun TodoRowCard(
    task: TodoItemUi,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = DailyZenThemeTokens.colors
    GradientSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DailyZenSpacing.md),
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
                        .clickable(onClick = onToggle)
                        .padding(DailyZenSpacing.xxs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(23.dp)
                            .clip(CircleShape)
                            .background(if (task.done) colors.habitDoneFill else Color.Transparent)
                            .then(
                                if (!task.done) {
                                    Modifier.border(1.5.dp, colors.habitBorder, CircleShape)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (task.done) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Done",
                                tint = colors.habitDoneIcon,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (task.done) colors.textMuted else colors.textPrimary,
                    )
                    if (task.dueDateLabel != null) {
                        Text(
                            text = task.dueDateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = task.priority.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (task.priority == TaskPriority.High) colors.primaryHighlight else colors.textMuted,
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete",
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TasksScreenPreview() {
    DailyZenTheme(reducedMotion = true) {
        var state by remember {
            mutableStateOf(
                TasksUiState(
                    tasks = listOf(
                        TodoItemUi("1", "Finish project documentation", TaskPriority.High, done = false),
                        TodoItemUi("2", "Review today’s lecture", TaskPriority.Normal, done = true),
                    )
                )
            )
        }
        TasksScreen(
            uiState = state,
            onBack = {},
            onToggleTask = {},
            onDeleteTask = {},
            onNewTask = { state = state.copy(showEditorSheet = true) },
            onDraftTitleChange = {},
            onDraftPriorityChange = {},
            onSaveTask = {},
            onDismissEditor = { state = state.copy(showEditorSheet = false) },
        )
    }
}
