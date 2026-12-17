package com.example.dailyzen.feature.journal.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientProgressBar
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.MoodSelector
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Composable
fun ReflectionScreen(
    uiState: ReflectionUiState,
    onAnswerChange: (String) -> Unit,
    onSelectMood: (MoodLevel?) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(
        modifier = modifier,
        isEditorial = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = DailyZenSpacing.screenHorizontal),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = DailyZenSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Close",
                        tint = colors.textPrimary,
                    )
                }
                Text(
                    text = uiState.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary,
                )
                Text(
                    text = "${uiState.currentStep + 1} / ${uiState.totalSteps}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryHighlight,
                )
            }

            GradientProgressBar(
                progress = (uiState.currentStep + 1).toFloat() / uiState.totalSteps.toFloat(),
            )

            Spacer(modifier = Modifier.height(DailyZenSpacing.xxl))

            Text(
                text = uiState.currentQuestion,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
            )

            Spacer(modifier = Modifier.height(DailyZenSpacing.lg))

            OutlinedTextField(
                value = uiState.currentAnswer,
                onValueChange = onAnswerChange,
                placeholder = { Text("Take a moment to reflect...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            if (uiState.isLastStep) {
                Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                Text(
                    text = "How are you feeling?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                MoodSelector(
                    selectedMood = uiState.mood,
                    onSelectMood = onSelectMood,
                )
            }

            Spacer(modifier = Modifier.height(DailyZenSpacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
            ) {
                if (uiState.currentStep > 0) {
                    OutlinedButton(
                        onClick = onPrevious,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Back", color = colors.textPrimary)
                    }
                }
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryOnAccent,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (uiState.isLastStep) "Complete" else "Next")
                }
            }

            Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReflectionStepPreview() {
    DailyZenTheme(reducedMotion = true) {
        ReflectionScreen(
            uiState = ReflectionUiState(
                isMorning = true,
                currentStep = 0,
            ),
            onAnswerChange = {},
            onSelectMood = {},
            onPrevious = {},
            onNext = {},
            onClose = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReflectionFinalStepPreview() {
    DailyZenTheme(reducedMotion = true) {
        ReflectionScreen(
            uiState = ReflectionUiState(
                isMorning = false,
                questions = DefaultEveningPrompts,
                answers = List(DefaultEveningPrompts.size) { "" },
                currentStep = DefaultEveningPrompts.lastIndex,
                mood = MoodLevel.Great,
            ),
            onAnswerChange = {},
            onSelectMood = {},
            onPrevious = {},
            onNext = {},
            onClose = {},
        )
    }
}
