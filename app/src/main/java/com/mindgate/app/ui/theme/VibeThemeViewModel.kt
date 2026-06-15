package com.mindgate.app.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindgate.app.data.local.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single source of truth for the active vibe + onboarding gate. Provided at
 * the activity scope so the whole app observes the same StateFlow — emitting a
 * new vibe re-skins every screen instantly (CLAUDE.md rule #2).
 */
@HiltViewModel
class VibeThemeViewModel @Inject constructor(
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    val selectedVibe: StateFlow<AppVibe> = prefs.selectedVibe
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppVibe.DEFAULT)

    val onboardingComplete: StateFlow<Boolean?> = prefs.onboardingComplete
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun selectVibe(vibe: AppVibe) {
        viewModelScope.launch { prefs.setSelectedVibe(vibe) }
    }

    fun completeOnboarding(vibe: AppVibe) {
        viewModelScope.launch {
            prefs.setSelectedVibe(vibe)
            prefs.setOnboardingComplete(true)
        }
    }
}
