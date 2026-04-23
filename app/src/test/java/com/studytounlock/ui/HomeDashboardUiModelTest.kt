package com.studytounlock.ui

import com.studytounlock.core.model.BlockType
import com.studytounlock.core.model.BlockedAppSummary
import com.studytounlock.core.model.DashboardSummary
import com.studytounlock.data.local.BlockedAppEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeDashboardUiModelTest {

    @Test
    fun toHomeDashboardUiModel_mapsExistingDashboardDataIntoStitchSections() {
        val state = MainUiState(
            blockedApps = listOf(
                blockedApp(packageName = "com.social.one", appName = "Instagram", isEnabled = true),
                blockedApp(packageName = "com.social.two", appName = "TikTok", isEnabled = true),
                blockedApp(packageName = "com.social.three", appName = "YouTube", isEnabled = false),
            ),
            dashboardSummary = DashboardSummary(
                totalBlockedAttempts = 12,
                passedReviews = 8,
                failedReviews = 1,
                totalMinutesUnlocked = 30,
                mostBlockedApps = listOf(
                    BlockedAppSummary("com.social.one", "Instagram", 7),
                ),
            ),
        )

        val model = state.toHomeDashboardUiModel()

        assertEquals(2, model.blocksActive)
        assertEquals(8, model.successfulUnlocks)
        assertEquals(5, model.dayStreak)
        assertEquals(4, model.level)
        assertEquals(listOf("Instagram", "TikTok"), model.currentlyBlocked.map { it.appName })
    }

    @Test
    fun mainBottomNavItems_matchesApprovedStitchShell() {
        assertEquals(
            listOf("Home", "Apps", "Study", "Analytics", "Settings"),
            mainBottomNavItems().map { it.label },
        )
    }

    @Test
    fun settingsUnlockMinuteOptions_includesOneMinutePresetFirst() {
        assertEquals(
            listOf(1, 5, 10, 15),
            settingsUnlockMinuteOptions(),
        )
    }

    @Test
    fun mainUiState_defaultsUnlockDurationToOneMinute() {
        assertEquals(1, MainUiState().defaultUnlockMinutes)
    }
}

private fun blockedApp(
    packageName: String,
    appName: String,
    isEnabled: Boolean,
) = BlockedAppEntity(
    packageName = packageName,
    appName = appName,
    blockType = BlockType.ALWAYS,
    isEnabled = isEnabled,
    createdAt = 0L,
    updatedAt = 0L,
)
