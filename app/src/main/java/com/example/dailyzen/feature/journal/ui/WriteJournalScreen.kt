package com.example.dailyzen.feature.journal.ui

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.MoodSelector
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

/**
 * Editorial journal editor: flat near-black surface, no cards or glass around the writing area.
 */
@Composable
fun WriteJournalScreen(
    uiState: WriteJournalUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onSelectMood: (MoodLevel?) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val canSave = uiState.title.isNotBlank() || uiState.body.isNotBlank()
    val pillShape = RoundedCornerShape(DailyZenRadii.pill)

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
                IconButton(onClick = onDiscard) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Discard",
                        tint = colors.textPrimary,
                    )
                }
                Text(
                    text = uiState.dateTimeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textMuted,
                )
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(
                            if (canSave) {
                                Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                            } else {
                                Brush.linearGradient(listOf(colors.surfaceSecondary, colors.surfaceSecondary))
                            }
                        )
                        .clickable(enabled = canSave, role = Role.Button, onClick = onSave)
                        .padding(
                            horizontal = DailyZenSpacing.md,
                            vertical = DailyZenSpacing.xs,
                        ),
                ) {
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canSave) colors.primaryOnAccent else colors.textMuted,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                BasicTextField(
                    value = uiState.title,
                    onValueChange = onTitleChange,
                    textStyle = MaterialTheme.typography.displayMedium.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = DailyZenSpacing.sm),
                    decorationBox = { inner ->
                        if (uiState.title.isEmpty()) {
                            Text(
                                text = "Title",
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.textMuted,
                            )
                        }
                        inner()
                    },
                )

                Spacer(modifier = Modifier.height(DailyZenSpacing.xs))

                BasicTextField(
                    value = uiState.body,
                    onValueChange = onBodyChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = DailyZenSpacing.sm),
                    decorationBox = { inner ->
                        if (uiState.body.isEmpty()) {
                            Text(
                                text = "Write your thoughts...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textMuted,
                            )
                        }
                        inner()
                    },
                )
            }

            HorizontalDivider(color = colors.hairline)
            Spacer(modifier = Modifier.height(DailyZenSpacing.sm))
            Text(
                text = "Mood (optional)",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
            MoodSelector(
                selectedMood = uiState.mood,
                onSelectMood = onSelectMood,
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.md))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WriteJournalPreview() {
    DailyZenTheme(reducedMotion = true) {
        WriteJournalScreen(
            uiState = WriteJournalUiState(
                title = "What brought you a moment of calm today?",
                body = "Sitting by the window with no notifications for twenty minutes.",
                dateTimeLabel = "Wed, Dec 16 · 9:15 PM",
                mood = MoodLevel.Good,
            ),
            onTitleChange = {},
            onBodyChange = {},
            onSelectMood = {},
            onSave = {},
            onDiscard = {},
        )
    }
}
