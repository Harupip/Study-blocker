package com.studytounlock.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.studytounlock.core.navigation.NavRoutes
import com.studytounlock.data.local.BlockedAppEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavRoutes.DASHBOARD

    LaunchedEffect(uiState.onboardingComplete) {
        if (!uiState.onboardingComplete) {
            navController.navigate(NavRoutes.ONBOARDING) {
                popUpTo(0)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Study to Unlock") })
        },
        bottomBar = {
            if (uiState.onboardingComplete) {
                NavigationBar {
                    listOf(
                        NavItem(NavRoutes.DASHBOARD, "Dashboard", Icons.Outlined.Home),
                        NavItem(NavRoutes.APP_PICKER, "Apps", Icons.Outlined.Apps),
                        NavItem(NavRoutes.STUDY_SETS, "Study", Icons.Outlined.MenuBook),
                        NavItem(NavRoutes.SETTINGS, "Settings", Icons.Outlined.Settings),
                    ).forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navController.navigate(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (uiState.onboardingComplete) NavRoutes.DASHBOARD else NavRoutes.ONBOARDING,
            modifier = Modifier.padding(padding),
        ) {
            composable(NavRoutes.ONBOARDING) {
                OnboardingScreen(
                    state = uiState,
                    onOpenAccessibility = { context.startActivity(viewModel.openAccessibilitySettings()) },
                    onOpenUsageAccess = { context.startActivity(viewModel.openUsageAccessSettings()) },
                    onContinue = {
                        viewModel.markOnboardingComplete()
                        navController.navigate(NavRoutes.DASHBOARD) {
                            popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                        }
                    },
                )
            }
            composable(NavRoutes.DASHBOARD) {
                DashboardScreen(state = uiState)
            }
            composable(NavRoutes.APP_PICKER) {
                AppPickerScreen(
                    state = uiState,
                    onToggle = viewModel::toggleBlockedApp,
                )
            }
            composable(NavRoutes.STUDY_SETS) {
                StudySetsScreen(
                    state = uiState,
                    onAddSet = viewModel::addQuestionSet,
                )
            }
            composable(NavRoutes.SETTINGS) {
                SettingsScreen(
                    state = uiState,
                    onStrictModeChanged = viewModel::setStrictMode,
                    onUnlockMinutesChanged = viewModel::setDefaultUnlockMinutes,
                    onOpenAccessibility = { context.startActivity(viewModel.openAccessibilitySettings()) },
                    onOpenUsageAccess = { context.startActivity(viewModel.openUsageAccessSettings()) },
                )
            }
        }
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
private fun OnboardingScreen(
    state: MainUiState,
    onOpenAccessibility: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onContinue: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Block social media until you review what matters.", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "This MVP blocks selected apps, intercepts launch attempts with AccessibilityService, and requires a short memory reinforcement session before unlocking.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        item {
            PermissionCard(
                title = "Accessibility Service",
                enabled = state.permissionStatus.accessibilityEnabled,
                description = "Required for active app interception and lock screen redirection.",
                actionLabel = "Open settings",
                onAction = onOpenAccessibility,
            )
        }
        item {
            PermissionCard(
                title = "Usage Access",
                enabled = state.permissionStatus.usageAccessEnabled,
                description = "Improves analytics and foreground-app verification.",
                actionLabel = "Grant access",
                onAction = onOpenUsageAccess,
            )
        }
        item {
            OutlinedButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Continue to app")
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    enabled: Boolean,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(if (enabled) "Enabled" else "Missing", color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Text(description)
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun DashboardScreen(state: MainUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Pause. Review. Then unlock.", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("The blocker is the core. Learning is the gate that slows impulsive app opening.")
        }
        item {
            MetricCard("Blocked attempts", state.dashboardSummary.totalBlockedAttempts.toString())
        }
        item {
            MetricCard("Passed reviews", state.dashboardSummary.passedReviews.toString())
        }
        item {
            MetricCard("Failed reviews", state.dashboardSummary.failedReviews.toString())
        }
        item {
            MetricCard("Minutes unlocked", state.dashboardSummary.totalMinutesUnlocked.toString())
        }
        if (state.dashboardSummary.mostBlockedApps.isNotEmpty()) {
            item {
                Text("Most blocked apps", style = MaterialTheme.typography.titleLarge)
            }
            items(state.dashboardSummary.mostBlockedApps) { app ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(app.appName)
                        Text("${app.attemptCount} attempts")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun AppPickerScreen(
    state: MainUiState,
    onToggle: (String, String, Boolean, Long?) -> Unit,
) {
    val blockedPackages = state.blockedApps.map { it.packageName }.toSet()
    val defaultSetId = state.questionSets.firstOrNull()?.id
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Choose distracting apps to block", style = MaterialTheme.typography.headlineMedium)
        }
        items(state.installedApps.filterNot { it.isSystemApp }) { app ->
            AppRow(
                appName = app.label,
                packageName = app.packageName,
                checked = blockedPackages.contains(app.packageName),
                onCheckedChange = { checked -> onToggle(app.packageName, app.label, checked, defaultSetId) },
            )
        }
    }
}

@Composable
private fun AppRow(
    appName: String,
    packageName: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(appName, style = MaterialTheme.typography.titleMedium)
                Text(packageName, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun StudySetsScreen(
    state: MainUiState,
    onAddSet: (String, String?) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Learning content", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Review sessions pull from due and weak items here instead of random challenges.")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                StudySetCreationCard(
                    title = title,
                    description = description,
                    onTitleChange = { title = it },
                    onDescriptionChange = { description = it },
                    onCreateSet = {
                        if (title.isNotBlank()) {
                            onAddSet(title.trim(), description.ifBlank { null })
                            title = ""
                            description = ""
                        }
                    },
                )
            }
        }
        items(state.questionSets) { set ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(set.title, style = MaterialTheme.typography.titleLarge)
                    set.description?.let { Text(it) }
                    Text(if (set.isUserCreated) "Custom set" else "Sample starter set")
                }
            }
        }
    }
}

@Composable
fun StudySetCreationCard(
    title: String,
    description: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCreateSet: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Set title") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { dismissKeyboard() },
            ),
        )
        OutlinedButton(
            onClick = {
                dismissKeyboard()
                onCreateSet()
            },
        ) {
            Text("Create set")
        }
    }
}

@Composable
private fun SettingsScreen(
    state: MainUiState,
    onStrictModeChanged: (Boolean) -> Unit,
    onUnlockMinutesChanged: (Int) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenUsageAccess: () -> Unit,
) {
    val options = listOf(5, 10, 15)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Default unlock duration", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { minutes ->
                            OutlinedButton(onClick = { onUnlockMinutesChanged(minutes) }) {
                                Text(if (state.defaultUnlockMinutes == minutes) "$minutes min selected" else "$minutes min")
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Strict mode", style = MaterialTheme.typography.titleMedium)
                        Text("Light friction only. It adds extra confirmation before changing important settings.")
                    }
                    Switch(
                        checked = state.strictModeEnabled,
                        onCheckedChange = onStrictModeChanged,
                    )
                }
            }
        }
        item {
            PermissionCard(
                title = "Accessibility Service",
                enabled = state.permissionStatus.accessibilityEnabled,
                description = "Blocking stops working if this permission is disabled.",
                actionLabel = "Open settings",
                onAction = onOpenAccessibility,
            )
        }
        item {
            PermissionCard(
                title = "Usage Access",
                enabled = state.permissionStatus.usageAccessEnabled,
                description = "Recommended for usage analytics and fallback foreground checks.",
                actionLabel = "Grant access",
                onAction = onOpenUsageAccess,
            )
        }
    }
}
