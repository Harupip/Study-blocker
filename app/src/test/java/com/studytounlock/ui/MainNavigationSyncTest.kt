package com.studytounlock.ui

import com.studytounlock.core.navigation.NavRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MainNavigationSyncTest {

    @Test
    fun syncMainRoute_redirectsCompletedUsersAwayFromOnboarding() {
        assertEquals(
            NavRoutes.DASHBOARD,
            syncMainRoute(
                onboardingComplete = true,
                currentRoute = NavRoutes.ONBOARDING,
            ),
        )
    }

    @Test
    fun syncMainRoute_redirectsIncompleteUsersBackToOnboarding() {
        assertEquals(
            NavRoutes.ONBOARDING,
            syncMainRoute(
                onboardingComplete = false,
                currentRoute = NavRoutes.APP_PICKER,
            ),
        )
    }

    @Test
    fun syncMainRoute_keepsCurrentDestinationWhenAlreadyValid() {
        assertNull(
            syncMainRoute(
                onboardingComplete = true,
                currentRoute = NavRoutes.APP_PICKER,
            ),
        )
    }
}
