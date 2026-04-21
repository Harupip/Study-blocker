package com.studytounlock.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "study_to_unlock_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val onboardingComplete: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETE] ?: false }
    val strictModeEnabled: Flow<Boolean> = context.dataStore.data.map { it[STRICT_MODE] ?: false }
    val defaultUnlockMinutes: Flow<Int> = context.dataStore.data.map { it[DEFAULT_UNLOCK_MINUTES] ?: 10 }
    val defaultPassThreshold: Flow<Int> = context.dataStore.data.map { it[DEFAULT_PASS_THRESHOLD] ?: 80 }

    suspend fun setOnboardingComplete(value: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETE] = value }
    }

    suspend fun setStrictModeEnabled(value: Boolean) {
        context.dataStore.edit { it[STRICT_MODE] = value }
    }

    suspend fun setDefaultUnlockMinutes(value: Int) {
        context.dataStore.edit { it[DEFAULT_UNLOCK_MINUTES] = value }
    }

    companion object {
        private val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        private val STRICT_MODE = booleanPreferencesKey("strict_mode_enabled")
        private val DEFAULT_UNLOCK_MINUTES = intPreferencesKey("default_unlock_minutes")
        private val DEFAULT_PASS_THRESHOLD = intPreferencesKey("default_pass_threshold")
    }
}
