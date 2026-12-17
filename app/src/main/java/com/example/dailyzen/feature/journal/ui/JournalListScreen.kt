package com.example.dailyzen.feature.journal.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.JournalEntryCard
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Composable
fun JournalListScreen(
    uiState: JournalListUiState,
    onSelectTab: (JournalTab) -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNewEntry: () -> Unit,
    onOpenEntry: (JournalEntryUiItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val filteredEntries = if (uiState.searchQuery.isBlank()) {
        uiState.entries
    } else {
        uiState.entries.filter {
            it.title.contains(uiState.searchQuery, ignoreCase = true) ||
                it.excerpt.contains(uiState.searchQuery, ignoreCase = true)
        }
    }

    DailyZenBackground(
        modifier = modifier,
        isEditorial = true,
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
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.error,
                    )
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
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                ) {
                    // Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Journal",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = colors.textPrimary,
                                )
                                if (uiState.dateLabel.isNotBlank()) {
                                    Text(
                                        text = uiState.dateLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(colors.segmentSelectedFill)
                                        .border(DailyZenSpacing.hairline, colors.hairline, CircleShape)
                                        .clickable(role = Role.Button, onClick = onToggleSearch),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isSearching) Icons.Outlined.Close else Icons.Outlined.Search,
                                        contentDescription = "Search entries",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DailyZenRadii.pill))
                                        .background(
                                            Brush.linearGradient(listOf(colors.primaryHighlight, colors.primary))
                                        )
                                        .clickable(role = Role.Button, onClick = onNewEntry)
                                        .padding(
                                            horizontal = DailyZenSpacing.md,
                                            vertical = DailyZenSpacing.sm,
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
                                        text = "New entry",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryOnAccent,
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isSearching) {
                        item {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = { Text("Search journal entries") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    item {
                        SegmentedTabBar(
                            items = JournalTab.entries,
                            selectedItem = uiState.selectedTab,
                            onSelect = onSelectTab,
                            labelProvider = { it.label },
                        )
                    }

                    if (filteredEntries.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = DailyZenSpacing.xxxl),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(40.dp),
                                )
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank()) {
                                        "No matching entries"
                                    } else {
                                        "No journal entries yet"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Capture a quiet thought, a small win, or how today felt.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                                Button(
                                    onClick = onNewEntry,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.primaryOnAccent,
                                    ),
                                ) {
                                    Text("Write your first entry")
                                }
                            }
                        }
                    } else {
                        items(filteredEntries, key = { it.id }) { entry ->
                            val photoSuffix = if (entry.imageCount > 0) {
                                " · ${entry.imageCount} photo${if (entry.imageCount == 1) "" else "s"}"
                            } else {
                                ""
                            }
                            JournalEntryCard(
                                title = entry.title,
                                excerpt = entry.excerpt,
                                timeLabel = "${entry.dateLabel} · ${entry.timeLabel}$photoSuffix",
                                mood = entry.mood,
                                onClick = { onOpenEntry(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JournalListEmptyPreview() {
    DailyZenTheme(reducedMotion = true) {
        JournalListScreen(
            uiState = JournalListUiState(dateLabel = "Wednesday, December 16"),
            onSelectTab = {},
            onToggleSearch = {},
            onSearchQueryChange = {},
            onNewEntry = {},
            onOpenEntry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun JournalListPopulatedPreview() {
    DailyZenTheme(reducedMotion = true) {
        JournalListScreen(
            uiState = JournalListUiState(
                dateLabel = "Wednesday, December 16",
                entries = listOf(
                    JournalEntryUiItem(
                        id = "1",
                        title = "Finding Focus",
                        excerpt = "Left my phone in the kitchen and finished a full chapter before looking at the clock.",
                        timeLabel = "8:15 AM",
                        dateLabel = "Dec 16",
                        mood = MoodLevel.Good,
                    ),
                    JournalEntryUiItem(
                        id = "2",
                        title = "A Quiet Reset",
                        excerpt = "Fresh air, clear desk, and a little space to think.",
                        timeLabel = "9:40 PM",
                        dateLabel = "Dec 15",
                        mood = MoodLevel.Great,
                    ),
                ),
            ),
            onSelectTab = {},
            onToggleSearch = {},
            onSearchQueryChange = {},
            onNewEntry = {},
            onOpenEntry = {},
        )
    }
}
