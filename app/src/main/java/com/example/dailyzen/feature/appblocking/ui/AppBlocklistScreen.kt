package com.example.dailyzen.feature.appblocking.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class BlockScheduleMode(val label: String) {
    FocusOnly("Focus only"),
    DailyWindow("Daily window"),
}

@Immutable
data class BlockableAppUi(
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean = false,
)

@Immutable
data class AppBlocklistUiState(
    val scheduleMode: BlockScheduleMode = BlockScheduleMode.FocusOnly,
    val hasUsageAccess: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val apps: List<BlockableAppUi> = emptyList(),
)

@Composable
fun AppBlocklistScreen(
    uiState: AppBlocklistUiState,
    onBack: () -> Unit,
    onSelectScheduleMode: (BlockScheduleMode) -> Unit,
    onRequestUsageAccess: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onToggleApp: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val blockedCount = uiState.apps.count { it.isBlocked }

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
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                        )
                    }
                    Text(
                        text = "Blocklist",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                    )
                }
            }

            // Best-effort blocking disclosure card
            item {
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                        verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = colors.accentAqua,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = if (blockedCount > 0) "Best-effort blocking ($blockedCount)" else "Best-effort blocking",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Android permissions can help detect interruptions during focus sessions, but cannot guarantee system-level blocking.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            // Schedule mode
            item {
                Column(verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs)) {
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                    SegmentedTabBar(
                        items = BlockScheduleMode.entries,
                        selectedItem = uiState.scheduleMode,
                        onSelect = onSelectScheduleMode,
                        labelProvider = { it.label },
                    )
                }
            }

            // Permission rationale cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm)) {
                    Text(
                        text = "Permissions",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                    PermissionStatusCard(
                        title = "Usage access",
                        detail = "Detects when a distracting app comes to the foreground.",
                        granted = uiState.hasUsageAccess,
                        onClick = onRequestUsageAccess,
                    )
                    PermissionStatusCard(
                        title = "Display over other apps",
                        detail = "Shows a calm reminder overlay when a listed app is opened.",
                        granted = uiState.hasOverlayPermission,
                        onClick = onRequestOverlayPermission,
                    )
                }
            }

            // App list
            item {
                Text(
                    text = "Apps",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
            }

            if (uiState.apps.isEmpty()) {
                item {
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                        ) {
                            Text(
                                text = "No apps loaded",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Installed apps will appear here once app discovery is connected.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(uiState.apps, key = { it.packageName }) { app ->
                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleApp(app.packageName) }
                                .padding(horizontal = DailyZenSpacing.md, vertical = DailyZenSpacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Smartphone,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                )
                            }
                            Switch(
                                checked = app.isBlocked,
                                onCheckedChange = { onToggleApp(app.packageName) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusCard(
    title: String,
    detail: String,
    granted: Boolean,
    onClick: () -> Unit,
) {
    val colors = DailyZenThemeTokens.colors
    val badgeShape = RoundedCornerShape(DailyZenRadii.pill)

    GradientSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DailyZenSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = DailyZenSpacing.sm)
                    .clip(badgeShape)
                    .background(if (granted) colors.success.copy(alpha = 0.16f) else colors.segmentSelectedFill)
                    .border(
                        DailyZenSpacing.hairline,
                        if (granted) colors.success.copy(alpha = 0.5f) else colors.hairline,
                        badgeShape,
                    )
                    .padding(horizontal = DailyZenSpacing.sm, vertical = DailyZenSpacing.xxs),
            ) {
                Text(
                    text = if (granted) "Granted" else "Grant",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (granted) colors.success else colors.primaryHighlight,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBlocklistPreview() {
    DailyZenTheme(reducedMotion = true) {
        var state by remember {
            mutableStateOf(
                AppBlocklistUiState(
                    hasUsageAccess = true,
                    apps = listOf(
                        BlockableAppUi("com.example.social", "Social Feed", isBlocked = true),
                        BlockableAppUi("com.example.video", "Short Video", isBlocked = false),
                    ),
                )
            )
        }
        AppBlocklistScreen(
            uiState = state,
            onBack = {},
            onSelectScheduleMode = { state = state.copy(scheduleMode = it) },
            onRequestUsageAccess = {},
            onRequestOverlayPermission = {},
            onToggleApp = { pkg ->
                state = state.copy(
                    apps = state.apps.map {
                        if (it.packageName == pkg) it.copy(isBlocked = !it.isBlocked) else it
                    }
                )
            },
        )
    }
}
