package com.example.dailyzen.feature.focus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.MoodSelector
import com.example.dailyzen.ui.components.formatTimerSeconds
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Composable
fun SessionCompleteScreen(
    uiState: SessionCompleteUiState,
    onSelectMood: (MoodLevel?) -> Unit,
    onSaveAndShowSummary: () -> Unit,
    onFinish: () -> Unit,
    onStartAnother: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val isFocus = uiState.modeLabel == FocusMode.Focus.label
    val pillShape = RoundedCornerShape(DailyZenRadii.pill)

    DailyZenBackground(
        modifier = modifier,
        showAmbientGlow = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(DailyZenSpacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = colors.primary,
                        spotColor = colors.primary,
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Completed",
                    tint = colors.primaryOnAccent,
                    modifier = Modifier.size(40.dp),
                )
            }

            Spacer(modifier = Modifier.height(DailyZenSpacing.lg))

            Text(
                text = if (uiState.isSaved) "Session summary" else "Session complete",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
            Text(
                text = if (isFocus) "You made time for what matters." else "A little space to reset.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(DailyZenSpacing.xl))

            GradientSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DailyZenSpacing.panelPadding),
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isFocus) uiState.tagLabel else uiState.modeLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = formatTimerSeconds(uiState.elapsedSeconds),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.primaryHighlight,
                        )
                    }

                    if (!uiState.isSaved) {
                        HorizontalDivider(color = colors.hairline)
                        Text(
                            text = "How do you feel?",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        MoodSelector(
                            selectedMood = uiState.selectedMood,
                            onSelectMood = onSelectMood,
                        )
                    } else {
                        Text(
                            text = (uiState.selectedMood?.let { "Mood · ${it.label}" } ?: "No mood recorded") +
                                " · Added to timeline",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(DailyZenSpacing.xl))

            if (!uiState.isSaved) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(pillShape)
                        .background(
                            Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                        )
                        .clickable(role = Role.Button, onClick = onSaveAndShowSummary),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "View summary",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryOnAccent,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = colors.primaryOnAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(pillShape)
                        .background(
                            Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                        )
                        .clickable(role = Role.Button, onClick = onFinish),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Finish",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryOnAccent,
                    )
                }
                Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
                OutlinedButton(
                    onClick = onStartAnother,
                    shape = pillShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Start another session", color = colors.textPrimary)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionCompletePreview() {
    DailyZenTheme(reducedMotion = true) {
        var state by remember {
            mutableStateOf(
                SessionCompleteUiState(
                    elapsedSeconds = 1500,
                    modeLabel = "Focus",
                    tagLabel = "Studying",
                    selectedMood = MoodLevel.Good,
                )
            )
        }
        SessionCompleteScreen(
            uiState = state,
            onSelectMood = { state = state.copy(selectedMood = it) },
            onSaveAndShowSummary = { state = state.copy(isSaved = true) },
            onFinish = {},
            onStartAnother = {},
        )
    }
}
