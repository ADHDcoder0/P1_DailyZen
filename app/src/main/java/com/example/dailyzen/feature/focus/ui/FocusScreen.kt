package com.example.dailyzen.feature.focus.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.FocusTimerRing
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    uiState: FocusUiState,
    onSelectMode: (FocusMode) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectTag: (String) -> Unit,
    onToggleStartPause: () -> Unit,
    onRequestStop: () -> Unit,
    onDismissStopSheet: () -> Unit,
    onConfirmStopAndReset: () -> Unit,
    onCompleteEarly: () -> Unit,
    onOpenBlocklist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(
        modifier = modifier,
        showAmbientGlow = true,
    ) {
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
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.error,
                            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                        )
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
                        top = DailyZenSpacing.lg,
                        bottom = DailyZenSpacing.bottomBarClearance,
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.lg),
                ) {
                    item {
                        Text(
                            text = if (uiState.mode == FocusMode.Focus) "Focus session" else uiState.mode.label,
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (!uiState.isActive) {
                        item {
                            SegmentedTabBar(
                                items = FocusMode.entries,
                                selectedItem = uiState.mode,
                                onSelect = onSelectMode,
                                labelProvider = { it.label },
                            )
                        }
                    }

                    item {
                        FocusTimerRing(
                            remainingSeconds = uiState.remainingSeconds,
                            totalSeconds = uiState.totalSeconds,
                            label = uiState.ringLabel,
                            isPaused = uiState.isPaused,
                        )
                    }

                    item {
                        if (!uiState.isActive) {
                            SegmentedTabBar(
                                items = uiState.mode.presetsMinutes,
                                selectedItem = uiState.selectedMinutes,
                                onSelect = onSelectDuration,
                                labelProvider = { "$it min" },
                            )
                        } else {
                            Text(
                                text = if (uiState.isRunning) {
                                    "Take it one breath at a time."
                                } else {
                                    "Resume when you’re ready."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Primary Start/Pause/Resume + Stop buttons
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val pillShape = RoundedCornerShape(DailyZenRadii.pill)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(pillShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(colors.primaryHighlight, colors.primary)
                                        )
                                    )
                                    .clickable(role = Role.Button, onClick = onToggleStartPause),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        tint = colors.primaryOnAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = when {
                                            uiState.isRunning -> "Pause"
                                            uiState.isActive -> "Resume"
                                            uiState.mode == FocusMode.Focus -> "Start focus"
                                            else -> "Start break"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryOnAccent,
                                    )
                                }
                            }

                            if (uiState.isActive) {
                                OutlinedButton(
                                    onClick = onRequestStop,
                                    shape = pillShape,
                                    modifier = Modifier.height(52.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Stop,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(DailyZenSpacing.xs))
                                    Text("Stop", color = colors.textPrimary)
                                }
                            }
                        }
                    }

                    // Tag picker & App blocklist shortcut (when idle in Focus mode)
                    if (!uiState.isActive && uiState.mode == FocusMode.Focus) {
                        item {
                            GradientSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                ) {
                                    Text(
                                        text = "Session tag",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                    ) {
                                        uiState.availableTags.forEach { tag ->
                                            val selected = tag == uiState.selectedTag
                                            val chipShape = RoundedCornerShape(DailyZenRadii.pill)
                                            Box(
                                                modifier = Modifier
                                                    .clip(chipShape)
                                                    .background(
                                                        if (selected) colors.primaryGlow else colors.segmentSelectedFill
                                                    )
                                                    .border(
                                                        DailyZenSpacing.hairline,
                                                        if (selected) colors.primaryHighlight else colors.hairline,
                                                        chipShape,
                                                    )
                                                    .clickable { onSelectTag(tag) }
                                                    .padding(
                                                        horizontal = DailyZenSpacing.md,
                                                        vertical = DailyZenSpacing.xs,
                                                    ),
                                            ) {
                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) colors.primaryHighlight else colors.textSecondary,
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(DailyZenRadii.control))
                                            .clickable(onClick = onOpenBlocklist)
                                            .padding(vertical = DailyZenSpacing.xs),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Shield,
                                                contentDescription = null,
                                                tint = colors.accentAqua,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Column {
                                                Text(
                                                    text = "App blocklist",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = colors.textPrimary,
                                                )
                                                Text(
                                                    text = if (uiState.blockedAppsCount == 0) {
                                                        "No app restrictions · Best-effort blocking"
                                                    } else {
                                                        "${uiState.blockedAppsCount} apps selected · Best-effort blocking"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.textMuted,
                                                )
                                            }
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
                    }

                    if (uiState.isActive) {
                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                            ) {
                                if (uiState.mode == FocusMode.Focus) {
                                    Text(
                                        text = "${uiState.selectedTag} · " +
                                            if (uiState.blockedAppsCount == 0) "No app restrictions"
                                            else "${uiState.blockedAppsCount} apps blocked (best-effort)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                    )
                                }
                                TextButton(
                                    onClick = onCompleteEarly,
                                    enabled = uiState.remainingSeconds < uiState.totalSeconds,
                                ) {
                                    Text(
                                        text = "Complete session",
                                        color = if (uiState.remainingSeconds < uiState.totalSeconds) {
                                            colors.primaryHighlight
                                        } else {
                                            colors.textMuted
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showEndSessionSheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissStopSheet,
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
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                ) {
                    Text(
                        text = "End session?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "You can save your elapsed focus time or discard and reset the timer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                    Button(
                        onClick = onCompleteEarly,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.primaryOnAccent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Save & complete")
                    }
                    OutlinedButton(
                        onClick = onConfirmStopAndReset,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Discard & reset", color = colors.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FocusIdlePreview() {
    DailyZenTheme(reducedMotion = true) {
        FocusScreen(
            uiState = FocusUiState(),
            onSelectMode = {},
            onSelectDuration = {},
            onSelectTag = {},
            onToggleStartPause = {},
            onRequestStop = {},
            onDismissStopSheet = {},
            onConfirmStopAndReset = {},
            onCompleteEarly = {},
            onOpenBlocklist = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FocusRunningPreview() {
    DailyZenTheme(reducedMotion = true) {
        FocusScreen(
            uiState = FocusUiState(
                isRunning = true,
                remainingSeconds = 1140,
            ),
            onSelectMode = {},
            onSelectDuration = {},
            onSelectTag = {},
            onToggleStartPause = {},
            onRequestStop = {},
            onDismissStopSheet = {},
            onConfirmStopAndReset = {},
            onCompleteEarly = {},
            onOpenBlocklist = {},
        )
    }
}
