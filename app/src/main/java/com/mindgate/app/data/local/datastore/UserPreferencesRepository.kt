package com.mindgate.app.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mindgate.app.ui.theme.AppVibe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "mindgate_prefs")

/**
 * Thin DataStore wrapper for the user preferences that the theme system and
 * navigation depend on. Only the keys needed so far are exposed; the rest of
 * UserPreferences (role, goals, soul vault, avatar) land in later sections.
 */
@Singleton
class UserPreferencesRepository @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) {
    private object Keys {
        val SELECTED_VIBE = stringPreferencesKey("selected_vibe")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    }

    val selectedVibe: Flow<AppVibe> = context.dataStore.data
        .map { AppVibe.fromKey(it[Keys.SELECTED_VIBE]) }

    val onboardingComplete: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.ONBOARDING_COMPLETE] ?: false }

    suspend fun setSelectedVibe(vibe: AppVibe) {
        context.dataStore.edit { it[Keys.SELECTED_VIBE] = vibe.key }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = complete }
    }
}
