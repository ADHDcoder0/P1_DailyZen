package com.example.dailyzen.ui.components

import android.os.Build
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
) {
    Home("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
    Analytics("analytics", "Analytics", Icons.Outlined.BarChart),
    Focus("pomodoro", "Focus", Icons.Outlined.Timer),
    Journal("Journal", "Journal", Icons.Outlined.Book),
    Settings("Setting", "Settings", Icons.Outlined.Settings),
}

@Composable
fun FloatingBottomBar(
    currentDestination: BottomNavDestination,
    onSelect: (BottomNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    isFocusRunning: Boolean = false,
) {
    val colors = DailyZenThemeTokens.colors
    val navInsets = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = maxOf(DailyZenSpacing.lg, navInsets)
    val pillShape = RoundedCornerShape(DailyZenRadii.pill)
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = DailyZenSpacing.md,
                end = DailyZenSpacing.md,
                bottom = bottomPadding,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Pill container
        Box(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
        ) {
            // Glass pill background
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .shadow(
                        elevation = 12.dp,
                        shape = pillShape,
                        ambientColor = colors.glassShadow,
                        spotColor = colors.glassShadow,
                    )
                    .clip(pillShape)
                    .border(
                        width = DailyZenSpacing.hairline,
                        color = colors.glassBorder,
                        shape = pillShape,
                    )
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (supportsBlur) {
                                Modifier
                                    .background(colors.navBarFill)
                                    .blur(28.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                            } else {
                                Modifier.background(colors.glassFillOpaque)
                            }
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = DailyZenSpacing.md,
                        vertical = DailyZenSpacing.xs,
                    ),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavDestination.entries.forEach { destination ->
                    val isCenter = destination == BottomNavDestination.Focus
                    val isSelected = currentDestination == destination
                    val label = if (isCenter && isFocusRunning) "In focus" else destination.label

                    if (isCenter) {
                        CenterFocusNavItem(
                            label = label,
                            icon = destination.icon,
                            selected = isSelected,
                            isRunning = isFocusRunning,
                            onClick = { onSelect(destination) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        StandardNavItem(
                            label = label,
                            icon = if (isSelected) destination.selectedIcon else destination.icon,
                            selected = isSelected,
                            onClick = { onSelect(destination) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) DailyZenMotion.pressScale else 1f,
        animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
        label = "nav_item_scale",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(DailyZenRadii.control))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics {
                this.selected = selected
                this.contentDescription = label
            }
            .padding(vertical = DailyZenSpacing.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .then(
                    if (selected) {
                        Modifier.background(
                            brush = Brush.radialGradient(
                                colors = listOf(colors.primaryGlow, Color.Transparent),
                            ),
                            shape = CircleShape,
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.primaryHighlight else colors.navBarInactive,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.primaryHighlight else colors.navBarInactive,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CenterFocusNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isRunning: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) DailyZenMotion.pressScale else 1f,
        animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
        label = "center_focus_scale",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics {
                this.selected = selected
                this.contentDescription = label
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Box(
            modifier = Modifier
                .offset(y = (-22).dp)
                .size(54.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = colors.primary,
                    spotColor = colors.primary,
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(colors.primaryHighlight, colors.primary),
                    )
                )
                .then(
                    if (selected || isRunning) {
                        Modifier.border(
                            width = 2.dp,
                            color = colors.textPrimary.copy(alpha = 0.45f),
                            shape = CircleShape,
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primaryOnAccent,
                modifier = Modifier.size(26.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected || isRunning) colors.primaryHighlight else colors.navBarInactive,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.offset(y = (-14).dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FloatingBottomBarPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground(showAmbientGlow = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xxl),
            ) {
                FloatingBottomBar(
                    currentDestination = BottomNavDestination.Home,
                    onSelect = {},
                    isFocusRunning = false,
                )
                FloatingBottomBar(
                    currentDestination = BottomNavDestination.Focus,
                    onSelect = {},
                    isFocusRunning = true,
                )
            }
        }
    }
}
