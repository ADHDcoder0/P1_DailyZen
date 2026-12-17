package com.example.dailyzen.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

/**
 * Editorial journal entry card (no glass blur per DESIGN.md §1 & §12).
 */
@Composable
fun JournalEntryCard(
    title: String,
    excerpt: String,
    timeLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    mood: MoodLevel? = null,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) DailyZenMotion.pressScale else 1f,
        animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
        label = "journal_card_scale",
    )
    val cardShape = RoundedCornerShape(DailyZenRadii.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .background(colors.backgroundElevated)
            .border(
                width = DailyZenSpacing.hairline,
                color = colors.hairline,
                shape = cardShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(DailyZenSpacing.panelPadding),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
            )
            if (mood != null) {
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
                        text = mood.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryHighlight,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
        Text(
            text = title.ifBlank { "Untitled entry" },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (excerpt.isNotBlank()) {
            Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
            Text(
                text = excerpt,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JournalEntryCardPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground(isEditorial = true) {
            Column(
                modifier = Modifier.padding(DailyZenSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
            ) {
                JournalEntryCard(
                    title = "Quiet morning before work",
                    excerpt = "Locked my phone away for an hour and finished the design notes without rushing.",
                    timeLabel = "8:24 AM",
                    mood = MoodLevel.Good,
                    onClick = {},
                )
                JournalEntryCard(
                    title = "",
                    excerpt = "Short note without mood.",
                    timeLabel = "10:15 PM",
                    mood = null,
                    onClick = {},
                )
            }
        }
    }
}
