package com.studytounlock.ui

import com.studytounlock.core.navigation.NavRoutes

internal fun syncMainRoute(
    onboardingComplete: Boolean,
    currentRoute: String?,
): String? = when {
    onboardingComplete && currentRoute == NavRoutes.ONBOARDING -> NavRoutes.DASHBOARD
    !onboardingComplete && currentRoute != null && currentRoute != NavRoutes.ONBOARDING -> NavRoutes.ONBOARDING
    else -> null
}
