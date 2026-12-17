package com.example.dailyzen.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.tooling.preview.Preview
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Immutable
data class SettingsUiState(
    val userName: String = "Alex",
    val dailyGoalMinutes: Int = 50,
    val dndEnabled: Boolean = false,
    val remindersEnabled: Boolean = true,
    val reduceMotion: Boolean = false,
    val plainBackground: Boolean = false,
)

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onNameChange: (String) -> Unit,
    onGoalMinutesChange: (Int) -> Unit,
    onToggleDnd: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onTogglePlainBackground: (Boolean) -> Unit,
    onOpenBlocklist: () -> Unit,
    onOpenOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = DailyZenSpacing.screenHorizontal,
                end = DailyZenSpacing.screenHorizontal,
                top = DailyZenSpacing.lg,
                bottom = DailyZenSpacing.bottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
        ) {
            item {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.textPrimary,
                )
            }

            // Profile & Daily Goal
            item {
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                    ) {
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        OutlinedTextField(
                            value = uiState.userName,
                            onValueChange = onNameChange,
                            label = { Text("Your name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                        Text(
                            text = "Daily focus goal",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textSecondary,
                        )
                        SegmentedTabBar(
                            items = listOf(25, 50, 90),
                            selectedItem = uiState.dailyGoalMinutes,
                            onSelect = onGoalMinutesChange,
                            labelProvider = { "$it min" },
                        )
                    }
                }
            }

            // Focus & Blocking
            item {
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                    ) {
                        Text(
                            text = "Focus & reminders",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        SettingSwitchRow(
                            label = "Do Not Disturb during focus",
                            checked = uiState.dndEnabled,
                            onCheckedChange = onToggleDnd,
                        )
                        HorizontalDivider(color = colors.hairline)
                        SettingSwitchRow(
                            label = "Daily reminders",
                            checked = uiState.remindersEnabled,
                            onCheckedChange = onToggleReminders,
                        )
                        HorizontalDivider(color = colors.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenBlocklist)
                                .padding(vertical = DailyZenSpacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "App blocklist",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Best-effort blocking & permissions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textSecondary,
                            )
                        }
                    }
                }
            }

            // Appearance & Motion
            item {
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                    ) {
                        Text(
                            text = "Appearance & motion",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        SettingSwitchRow(
                            label = "Reduce motion",
                            checked = uiState.reduceMotion,
                            onCheckedChange = onToggleReduceMotion,
                        )
                        HorizontalDivider(color = colors.hairline)
                        SettingSwitchRow(
                            label = "Plain midnight background",
                            checked = uiState.plainBackground,
                            onCheckedChange = onTogglePlainBackground,
                        )
                    }
                }
            }

            // Onboarding replay
            item {
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenOnboarding)
                            .padding(DailyZenSpacing.panelPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Onboarding",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Open onboarding",
                            tint = colors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = DailyZenThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = DailyZenSpacing.xxs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    DailyZenTheme(reducedMotion = true) {
        var state by remember { mutableStateOf(SettingsUiState()) }
        SettingsScreen(
            uiState = state,
            onNameChange = { state = state.copy(userName = it) },
            onGoalMinutesChange = { state = state.copy(dailyGoalMinutes = it) },
            onToggleDnd = { state = state.copy(dndEnabled = it) },
            onToggleReminders = { state = state.copy(remindersEnabled = it) },
            onToggleReduceMotion = { state = state.copy(reduceMotion = it) },
            onTogglePlainBackground = { state = state.copy(plainBackground = it) },
            onOpenBlocklist = {},
            onOpenOnboarding = {},
        )
    }
}
