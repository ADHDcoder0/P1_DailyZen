package com.example.dailyzen.feature.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientProgressBar
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

private val OnboardingTitles = listOf(
    "Find your rhythm.",
    "A little time for yourself",
    "One day at a time",
    "What should we call you?",
    "Your daily focus goal",
    "Build a routine",
    "Your first timer",
    "A gentle reminder",
    "Limit interruptions",
    "You’re ready.",
)

private val StarterHabits = listOf(
    "Drink water",
    "Read for 15 minutes",
    "Mindful breathing",
)

@Immutable
data class WelcomeUiState(
    val step: Int = 0,
    val name: String = "",
    val dailyGoalMinutes: Int = 50,
    val selectedHabits: List<String> = StarterHabits,
    val defaultTimerMinutes: Int = 25,
    val reflectionReminderEnabled: Boolean = true,
    val isFinished: Boolean = false,
) {
    val totalSteps: Int get() = OnboardingTitles.size
    val title: String get() = OnboardingTitles.getOrElse(step) { OnboardingTitles.last() }
    val isLastStep: Boolean get() = step >= totalSteps - 1
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    uiState: WelcomeUiState,
    onNameChange: (String) -> Unit,
    onGoalChange: (Int) -> Unit,
    onToggleHabit: (String) -> Unit,
    onTimerMinutesChange: (Int) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(
        modifier = modifier,
        showAmbientGlow = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = DailyZenSpacing.screenHorizontal),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.padding(top = DailyZenSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.lg),
            ) {
                GradientProgressBar(
                    progress = (uiState.step + 1).toFloat() / uiState.totalSteps.toFloat(),
                )
                Text(
                    text = uiState.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.textPrimary,
                )

                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DailyZenSpacing.panelPadding),
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                    ) {
                        when (uiState.step) {
                            0 -> Text(
                                text = "Focus with intention. Reflect with honesty. Understand your growth.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                            )
                            1 -> Text(
                                text = "DailyZen brings focused work and quiet reflection together. No account needed.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                            )
                            2 -> {
                                OnboardingFeatureRow(Icons.Outlined.Timer, "Focus on one thing.")
                                OnboardingFeatureRow(Icons.Outlined.Spa, "Build a habit.")
                                OnboardingFeatureRow(Icons.Outlined.EditNote, "Write about your day.")
                            }
                            3 -> OutlinedTextField(
                                value = uiState.name,
                                onValueChange = { if (it.length <= 16) onNameChange(it) },
                                label = { Text("Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            4 -> SegmentedTabBar(
                                items = listOf(25, 50, 90),
                                selectedItem = uiState.dailyGoalMinutes,
                                onSelect = onGoalChange,
                                labelProvider = { "$it min" },
                            )
                            5 -> FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                            ) {
                                StarterHabits.forEach { habit ->
                                    val selected = habit in uiState.selectedHabits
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
                                            .clickable { onToggleHabit(habit) }
                                            .padding(
                                                horizontal = DailyZenSpacing.md,
                                                vertical = DailyZenSpacing.xs,
                                            ),
                                    ) {
                                        Text(
                                            text = habit,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) colors.primaryHighlight else colors.textSecondary,
                                        )
                                    }
                                }
                            }
                            6 -> {
                                Text(
                                    text = "Minutes per session",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                                SegmentedTabBar(
                                    items = listOf(25, 40, 55),
                                    selectedItem = uiState.defaultTimerMinutes,
                                    onSelect = onTimerMinutesChange,
                                    labelProvider = { "$it min" },
                                )
                            }
                            7 -> {
                                Text(
                                    text = "Notifications can gently remind you to reflect. You can change this anytime in Settings.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Daily reflection reminder",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                    )
                                    Switch(
                                        checked = uiState.reflectionReminderEnabled,
                                        onCheckedChange = onToggleReminder,
                                    )
                                }
                            }
                            8 -> Text(
                                text = "Best-effort app blocking can remind you when distracting apps are opened during focus sessions, if you choose to grant permissions later.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                            else -> Text(
                                text = "Welcome, ${uiState.name.ifBlank { "Alex" }}. Daily goal: ${uiState.dailyGoalMinutes} min · ${uiState.selectedHabits.size} starter habits.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = DailyZenSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
            ) {
                if (uiState.step > 0) {
                    OutlinedButton(
                        onClick = onPrevious,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Back", color = colors.textPrimary)
                    }
                }
                Button(
                    onClick = { if (uiState.isLastStep) onFinish() else onNext() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryOnAccent,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (uiState.isLastStep) "Get started" else "Next")
                }
            }
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    val colors = DailyZenThemeTokens.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primaryHighlight,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    DailyZenTheme(reducedMotion = true) {
        var state by remember { mutableStateOf(WelcomeUiState(step = 2)) }
        WelcomeScreen(
            uiState = state,
            onNameChange = { state = state.copy(name = it) },
            onGoalChange = { state = state.copy(dailyGoalMinutes = it) },
            onToggleHabit = {},
            onTimerMinutesChange = { state = state.copy(defaultTimerMinutes = it) },
            onToggleReminder = { state = state.copy(reflectionReminderEnabled = it) },
            onPrevious = { state = state.copy(step = (state.step - 1).coerceAtLeast(0)) },
            onNext = { state = state.copy(step = (state.step + 1).coerceAtMost(state.totalSteps - 1)) },
            onFinish = {},
        )
    }
}
