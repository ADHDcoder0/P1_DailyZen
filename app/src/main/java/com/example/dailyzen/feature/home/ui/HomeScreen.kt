package com.example.dailyzen.feature.home.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.R
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.DateSelector
import com.example.dailyzen.ui.components.FocusWaves
import com.example.dailyzen.ui.components.GradientProgressBar
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.MoodSelector
import com.example.dailyzen.ui.components.ReflectionCard
import com.example.dailyzen.ui.components.ReflectionPeriod
import com.example.dailyzen.ui.components.buildWeekDays
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSelectDay: (Int) -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenMoodCheckIn: () -> Unit,
    onDismissMoodSheet: () -> Unit,
    onSelectCheckInMood: (MoodLevel?) -> Unit,
    onChangeCheckInNote: (String) -> Unit,
    onSaveMoodCheckIn: () -> Unit,
    onOpenReflection: (ReflectionPeriod) -> Unit,
    onOpenJournalPrompt: (String) -> Unit,
    onOpenFocus: () -> Unit,
    onToggleHabit: (String) -> Unit,
    onOpenHabits: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTasks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(
        modifier = modifier,
        showAmbientGlow = true,
    ) {
        // Coastal lighthouse hero behind top section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.coast),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.69f to Color.Transparent,
                            1.0f to colors.background,
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to colors.background.copy(alpha = 0.73f),
                            0.7f to Color.Transparent,
                        )
                    )
            )
        }

        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            }
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(DailyZenSpacing.screenHorizontal),
                    contentAlignment = Alignment.Center,
                ) {
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(DailyZenSpacing.panelPadding)) {
                            Text(
                                text = "Unable to load Home",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.error,
                            )
                            Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                            Text(
                                text = uiState.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(
                        start = DailyZenSpacing.screenHorizontal,
                        end = DailyZenSpacing.screenHorizontal,
                        top = DailyZenSpacing.md,
                        bottom = DailyZenSpacing.bottomBarClearance,
                    ),
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                ) {
                    // Header bar: Brand + Timeline pill + Avatar
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "DailyZen",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DailyZenRadii.pill))
                                        .background(colors.segmentSelectedFill)
                                        .border(
                                            DailyZenSpacing.hairline,
                                            colors.hairline,
                                            RoundedCornerShape(DailyZenRadii.pill),
                                        )
                                        .clickable(role = Role.Button, onClick = onOpenTimeline)
                                        .padding(
                                            horizontal = DailyZenSpacing.md,
                                            vertical = DailyZenSpacing.xs,
                                        ),
                                    horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.History,
                                        contentDescription = "Daily timeline",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Timeline",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                    )
                                }
                                Image(
                                    painter = painterResource(id = R.drawable.morning),
                                    contentDescription = "Profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, colors.textPrimary.copy(alpha = 0.46f), CircleShape),
                                )
                            }
                        }
                    }

                    // Hero greeting + DateSelector
                    item {
                        Column(modifier = Modifier.padding(top = DailyZenSpacing.md, bottom = DailyZenSpacing.xs)) {
                            Text(
                                text = buildAnnotatedString {
                                    append("Good ${uiState.greetingPeriod}, ${uiState.userName.ifBlank { "Alex" }}")
                                    withStyle(SpanStyle(color = colors.primaryHighlight)) {
                                        append(".")
                                    }
                                },
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                            Text(
                                text = uiState.selectedDateLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.heroSubtitle,
                            )
                            Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                            DateSelector(
                                days = uiState.weekDays,
                                selectedIndex = uiState.selectedDayIndex,
                                onSelectDay = { idx, _ -> onSelectDay(idx) },
                            )
                        }
                    }

                    // Daily reflections header + Mood check-in CTA
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Daily reflections",
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.textPrimary,
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DailyZenRadii.control))
                                    .clickable(enabled = !uiState.isFutureDay, onClick = onOpenMoodCheckIn)
                                    .padding(DailyZenSpacing.xxs),
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SentimentSatisfied,
                                    contentDescription = null,
                                    tint = colors.primaryHighlight,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Mood check-in",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primaryHighlight,
                                )
                            }
                        }
                    }

                    // Morning & Evening ReflectionCard pair
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                        ) {
                            ReflectionCard(
                                period = ReflectionPeriod.Morning,
                                done = uiState.morningDone,
                                onClick = { onOpenReflection(ReflectionPeriod.Morning) },
                                modifier = Modifier.weight(1f),
                            )
                            ReflectionCard(
                                period = ReflectionPeriod.Evening,
                                done = uiState.eveningDone,
                                onClick = { onOpenReflection(ReflectionPeriod.Evening) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Daily journal prompt card
                    item {
                        GradientSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = !uiState.isFutureDay,
                                    role = Role.Button,
                                    onClick = { onOpenJournalPrompt(uiState.dailyPrompt) },
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(DailyZenSpacing.panelPadding),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = colors.primaryHighlight,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "DAILY JOURNAL PROMPT",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.primaryHighlight,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                                    Text(
                                        text = uiState.dailyPrompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary,
                                    )
                                }
                                Spacer(modifier = Modifier.width(DailyZenSpacing.md))
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(colors.segmentSelectedFill)
                                        .border(DailyZenSpacing.hairline, colors.hairline, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = "Write",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Today's rhythm header
                    item {
                        Text(
                            text = if (uiState.isToday) "Today’s rhythm" else "Daily rhythm",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = DailyZenSpacing.xs),
                        )
                    }

                    // Focus session wave card
                    item {
                        val cardShape = RoundedCornerShape(DailyZenRadii.card)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(colors.focusCardStart, colors.focusCardEnd),
                                    ),
                                    shape = cardShape,
                                )
                                .border(DailyZenSpacing.hairline, colors.hairline, cardShape)
                                .clickable(role = Role.Button, onClick = onOpenFocus),
                        ) {
                            FocusWaves(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .fillMaxWidth(0.7f)
                                    .height(96.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(DailyZenSpacing.panelPadding),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = if (uiState.isFocusActive) "Return to session" else "Focus session",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary,
                                    )
                                    Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                                    Text(
                                        text = uiState.focusSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = "Start focus",
                                        tint = colors.primaryOnAccent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Daily habits card
                    item {
                        val doneCount = uiState.habits.count { it.done }
                        val totalHabits = uiState.habits.size
                        GradientSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(DailyZenSpacing.panelPadding)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.clickable(onClick = onOpenHabits),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Daily habits",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = colors.textPrimary,
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        text = "$doneCount of $totalHabits",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.habitDoneFill,
                                    )
                                }
                                Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                                GradientProgressBar(
                                    progress = if (totalHabits == 0) 0f else doneCount.toFloat() / totalHabits,
                                )
                                Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                                if (uiState.habits.isEmpty()) {
                                    Text(
                                        text = "Add a habit",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryHighlight,
                                        modifier = Modifier
                                            .clickable(onClick = onOpenHabits)
                                            .padding(vertical = DailyZenSpacing.xs),
                                    )
                                } else {
                                    uiState.habits.forEachIndexed { idx, habit ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = colors.hairline)
                                        }
                                        val icon = when (habit.kindIndex % 3) {
                                            0 -> Icons.Outlined.WaterDrop
                                            1 -> Icons.Outlined.Book
                                            else -> Icons.Outlined.Air
                                        }
                                        val iconTint = when (habit.kindIndex % 3) {
                                            0 -> colors.analytics
                                            1 -> colors.eveningAccent
                                            else -> colors.habitDoneFill
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !uiState.isFutureDay) {
                                                    onToggleHabit(habit.id)
                                                }
                                                .padding(vertical = DailyZenSpacing.sm),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = iconTint,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                                Text(
                                                    text = habit.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = colors.textPrimary,
                                                )
                                            }
                                            TickCircle(done = habit.done)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // To-do preview card
                    item {
                        val doneTasks = uiState.tasks.count { it.done }
                        GradientSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(DailyZenSpacing.panelPadding)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenTasks),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "To-do · $doneTasks/${uiState.tasks.size}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                        contentDescription = "Open tasks",
                                        tint = colors.textSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                                if (uiState.tasks.isEmpty()) {
                                    Text(
                                        text = "Plan your day",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryHighlight,
                                        modifier = Modifier
                                            .clickable(onClick = onOpenTasks)
                                            .padding(vertical = DailyZenSpacing.xs),
                                    )
                                } else {
                                    uiState.tasks.forEach { task ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onToggleTask(task.id) }
                                                .padding(vertical = DailyZenSpacing.xs),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                TickCircle(done = task.done)
                                                Text(
                                                    text = task.title,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                                                    ),
                                                    color = if (task.done) colors.textMuted else colors.textPrimary,
                                                )
                                            }
                                            Text(
                                                text = task.priority,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (task.priority == "High") colors.primaryHighlight else colors.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Streak card
                    item {
                        GradientSurface(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(DailyZenSpacing.panelPadding),
                                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                            ) {
                                Text(
                                    text = "${uiState.streakDays} day streak",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${uiState.focusedMinutes} / ${uiState.focusGoalMinutes} min focused",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                                GradientProgressBar(
                                    progress = if (uiState.focusGoalMinutes <= 0) 0f
                                    else uiState.focusedMinutes.toFloat() / uiState.focusGoalMinutes.toFloat(),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showMoodSheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissMoodSheet,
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
                        text = "How are you feeling?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    MoodSelector(
                        selectedMood = uiState.checkInMood,
                        onSelectMood = onSelectCheckInMood,
                    )
                    OutlinedTextField(
                        value = uiState.checkInNote,
                        onValueChange = onChangeCheckInNote,
                        label = { Text("Optional note") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                    )
                    Button(
                        onClick = onSaveMoodCheckIn,
                        enabled = uiState.checkInMood != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.primaryOnAccent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Save check-in")
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                }
            }
        }
    }
}

@Composable
private fun TickCircle(done: Boolean) {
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
private fun HomeEmptyPreview() {
    DailyZenTheme(reducedMotion = true) {
        HomeScreen(
            uiState = HomeUiState(
                weekDays = buildWeekDays(),
                selectedDayIndex = 2,
                selectedDateLabel = "Wednesday, December 16",
            ),
            onSelectDay = {},
            onOpenTimeline = {},
            onOpenMoodCheckIn = {},
            onDismissMoodSheet = {},
            onSelectCheckInMood = {},
            onChangeCheckInNote = {},
            onSaveMoodCheckIn = {},
            onOpenReflection = {},
            onOpenJournalPrompt = {},
            onOpenFocus = {},
            onToggleHabit = {},
            onOpenHabits = {},
            onToggleTask = {},
            onOpenTasks = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePopulatedPreview() {
    DailyZenTheme(reducedMotion = true) {
        HomeScreen(
            uiState = HomeUiState(
                weekDays = buildWeekDays(),
                selectedDayIndex = 2,
                selectedDateLabel = "Wednesday, December 16",
                morningDone = true,
                habits = listOf(
                    HomeHabitItem("1", "Hydrate", done = true, kindIndex = 0),
                    HomeHabitItem("2", "Read 20 pages", done = false, kindIndex = 1),
                    HomeHabitItem("3", "Mindful breathing", done = false, kindIndex = 2),
                ),
                tasks = listOf(
                    HomeTaskItem("t1", "Finish project documentation", priority = "High", done = false),
                    HomeTaskItem("t2", "Review today’s lecture", priority = "Normal", done = true),
                ),
                streakDays = 6,
                focusedMinutes = 35,
            ),
            onSelectDay = {},
            onOpenTimeline = {},
            onOpenMoodCheckIn = {},
            onDismissMoodSheet = {},
            onSelectCheckInMood = {},
            onChangeCheckInNote = {},
            onSaveMoodCheckIn = {},
            onOpenReflection = {},
            onOpenJournalPrompt = {},
            onOpenFocus = {},
            onToggleHabit = {},
            onOpenHabits = {},
            onToggleTask = {},
            onOpenTasks = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeLoadingPreview() {
    DailyZenTheme(reducedMotion = true) {
        HomeScreen(
            uiState = HomeUiState(isLoading = true),
            onSelectDay = {},
            onOpenTimeline = {},
            onOpenMoodCheckIn = {},
            onDismissMoodSheet = {},
            onSelectCheckInMood = {},
            onChangeCheckInNote = {},
            onSaveMoodCheckIn = {},
            onOpenReflection = {},
            onOpenJournalPrompt = {},
            onOpenFocus = {},
            onToggleHabit = {},
            onOpenHabits = {},
            onToggleTask = {},
            onOpenTasks = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeErrorPreview() {
    DailyZenTheme(reducedMotion = true) {
        HomeScreen(
            uiState = HomeUiState(errorMessage = "Could not load today's records."),
            onSelectDay = {},
            onOpenTimeline = {},
            onOpenMoodCheckIn = {},
            onDismissMoodSheet = {},
            onSelectCheckInMood = {},
            onChangeCheckInNote = {},
            onSaveMoodCheckIn = {},
            onOpenReflection = {},
            onOpenJournalPrompt = {},
            onOpenFocus = {},
            onToggleHabit = {},
            onOpenHabits = {},
            onToggleTask = {},
            onOpenTasks = {},
        )
    }
}
