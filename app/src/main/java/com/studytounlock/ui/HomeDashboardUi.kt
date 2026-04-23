package com.studytounlock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.studytounlock.core.navigation.NavRoutes
import com.studytounlock.data.local.BlockedAppEntity

internal data class HomeDashboardUiModel(
    val blocksActive: Int,
    val successfulUnlocks: Int,
    val dayStreak: Int,
    val level: Int,
    val currentlyBlocked: List<BlockedAppEntity>,
)

internal data class MainBottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

internal fun MainUiState.toHomeDashboardUiModel(): HomeDashboardUiModel {
    val activeApps = blockedApps.filter { it.isEnabled }
    return HomeDashboardUiModel(
        blocksActive = activeApps.size,
        successfulUnlocks = dashboardSummary.passedReviews,
        // TODO: Replace these placeholders when a real streak and level data source exists.
        dayStreak = 5,
        level = 4,
        currentlyBlocked = activeApps,
    )
}

internal fun mainBottomNavItems(): List<MainBottomNavItem> = listOf(
    MainBottomNavItem(NavRoutes.DASHBOARD, "Home", Icons.Outlined.Home),
    MainBottomNavItem(NavRoutes.APP_PICKER, "Apps", Icons.Outlined.Apps),
    MainBottomNavItem(NavRoutes.STUDY_SETS, "Study", Icons.Outlined.MenuBook),
    MainBottomNavItem(NavRoutes.ANALYTICS, "Analytics", Icons.Outlined.QueryStats),
    MainBottomNavItem(NavRoutes.SETTINGS, "Settings", Icons.Outlined.Settings),
)

internal fun settingsUnlockMinuteOptions(): List<Int> = listOf(1, 5, 10, 15)

private val screenBackground = Color(0xFFF5FAF3)
private val surfaceCard = Color(0xFFFFFFFF)
private val primaryGreen = Color(0xFF246C31)
private val softGreen = Color(0xFFCFE8C8)
private val mutedText = Color(0xFF5C695D)
private val peach = Color(0xFFF6D9C7)
private val sky = Color(0xFFD7EEF8)
private val lineColor = Color(0xFFD8E4D6)

@Composable
internal fun HomeDashboardScreen(
    state: MainUiState,
    onLockAppsClick: () -> Unit,
    onStudySetsClick: () -> Unit,
    onEditBlockedClick: () -> Unit,
) {
    val model = state.toHomeDashboardUiModel()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground),
        contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            DashboardHeader()
        }
        item {
            FocusSummaryCard(model = model)
        }
        item {
            QuickActionsRow(
                onLockAppsClick = onLockAppsClick,
                onStudySetsClick = onStudySetsClick,
            )
        }
        item {
            CurrentlyBlockedSection(
                blockedApps = model.currentlyBlocked,
                onEditBlockedClick = onEditBlockedClick,
            )
        }
    }
}

@Composable
internal fun AnalyticsPlaceholderScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceCard),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Outlined.QueryStats,
                    contentDescription = null,
                    tint = primaryGreen,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = "Analytics is coming soon",
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryGreen,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "This tab is wired so the final analytics screen can land here later without changing navigation again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedText,
                    textAlign = TextAlign.Center,
                )
                // TODO: Replace this placeholder with the real AnalyticsScreen once analytics UI is implemented.
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFB8E4B6), Color(0xFFE8F7E6)))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "S",
                    color = primaryGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Study to Unlock",
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryGreen,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "One intentional unlock at a time",
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedText,
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = Color(0xFFEAF5E8),
            tonalElevation = 0.dp,
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = primaryGreen,
                )
            }
        }
    }
}

@Composable
private fun FocusSummaryCard(model: HomeDashboardUiModel) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(surfaceCard, Color(0xFFF0F8EE)),
                    ),
                )
                .padding(20.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(120.dp)
                    .clip(RoundedCornerShape(bottomStart = 60.dp))
                    .background(Color(0x1F7BC47F)),
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Today's Focus",
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryGreen,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Keep growing your mindful moments.",
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedText,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFF0F6EC),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = primaryGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Level ${model.level}",
                                style = MaterialTheme.typography.labelMedium,
                                color = primaryGreen,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryMetricCard(
                        title = "Blocks\nActive",
                        value = model.blocksActive.toString(),
                        modifier = Modifier.weight(1f),
                        containerColor = Color(0xFFF1F8ED),
                    )
                    SummaryMetricCard(
                        title = "Successful\nUnlocks",
                        value = model.successfulUnlocks.toString(),
                        modifier = Modifier.weight(1f),
                        containerColor = peach,
                    )
                    SummaryMetricCard(
                        title = "Day\nStreak",
                        value = model.dayStreak.toString(),
                        modifier = Modifier.weight(1f),
                        containerColor = sky,
                        trailingIcon = Icons.Rounded.LocalFireDepartment,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    containerColor: Color,
    trailingIcon: ImageVector? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(containerColor)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = primaryGreen,
                fontWeight = FontWeight.Bold,
            )
            trailingIcon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = Color(0xFFE2A500),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = mutedText,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun QuickActionsRow(
    onLockAppsClick: () -> Unit,
    onStudySetsClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF253328),
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard(
                title = "Lock Apps",
                subtitle = "Select apps to block",
                icon = Icons.Rounded.Lock,
                accent = softGreen,
                modifier = Modifier.weight(1f),
                onClick = onLockAppsClick,
            )
            QuickActionCard(
                title = "Study Sets",
                subtitle = "Add questions to unlock",
                icon = Icons.Rounded.MenuBook,
                accent = sky,
                modifier = Modifier.weight(1f),
                onClick = onStudySetsClick,
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = accent,
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = primaryGreen,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryGreen,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedText,
                )
            }
        }
    }
}

@Composable
private fun CurrentlyBlockedSection(
    blockedApps: List<BlockedAppEntity>,
    onEditBlockedClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Currently Blocked",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF253328),
                    fontWeight = FontWeight.SemiBold,
                )
                TextButton(onClick = onEditBlockedClick) {
                    Text("Edit")
                }
            }

            if (blockedApps.isEmpty()) {
                EmptyBlockedAppsState(onEditBlockedClick = onEditBlockedClick)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    blockedApps.forEach { app ->
                        BlockedAppChip(app = app)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyBlockedAppsState(onEditBlockedClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(width = 1.dp, color = lineColor, shape = RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "No apps are blocked yet.",
            style = MaterialTheme.typography.titleSmall,
            color = primaryGreen,
        )
        Text(
            text = "Add a few distracting apps first and they will appear here.",
            style = MaterialTheme.typography.bodySmall,
            color = mutedText,
        )
        Button(onClick = onEditBlockedClick) {
            Text("Choose apps")
        }
    }
}

@Composable
private fun BlockedAppChip(app: BlockedAppEntity) {
    Column(
        modifier = Modifier.width(86.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF9ED7B2), Color(0xFFE6F3E3)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = app.appName.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = primaryGreen,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = app.appName,
            style = MaterialTheme.typography.labelSmall,
            color = mutedText,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}
