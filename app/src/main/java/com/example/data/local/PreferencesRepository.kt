package com.example.data.local

import android.content.Context
import com.example.data.UsageWindowCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TextSizePreference(val scale: Float) {
    NORMAL(0.94f),
    LARGE(1.04f),
    EXTRA_LARGE(1.16f)
}

enum class LayoutDirectionPreference {
    AUTO,
    LTR,
    RTL
}

data class UserPreferences(
    val hasCompletedOnboarding: Boolean = false,
    val isAge18Confirmed: Boolean = false,
    val isInLocalPreview: Boolean = false,
    val textSize: TextSizePreference = TextSizePreference.LARGE,
    val layoutDirection: LayoutDirectionPreference = LayoutDirectionPreference.AUTO,
    val freeWindowStartMillis: Long? = null
)

class PreferencesRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _preferences = MutableStateFlow(readFromPrefs())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun readFromPrefs(): UserPreferences {
        val textSizeName = prefs.getString(KEY_TEXT_SIZE, TextSizePreference.LARGE.name)
        val textSize = TextSizePreference.entries.firstOrNull { it.name == textSizeName }
            ?: TextSizePreference.LARGE

        val directionName = prefs.getString(KEY_DIRECTION, LayoutDirectionPreference.AUTO.name)
        val direction = LayoutDirectionPreference.entries.firstOrNull { it.name == directionName }
            ?: LayoutDirectionPreference.AUTO

        val windowStart = if (prefs.contains(KEY_WINDOW_START)) {
            prefs.getLong(KEY_WINDOW_START, 0L).takeIf { it > 0L }
        } else {
            null
        }

        return UserPreferences(
            hasCompletedOnboarding = prefs.getBoolean(KEY_ONBOARDING_DONE, false),
            isAge18Confirmed = prefs.getBoolean(KEY_AGE_CONFIRMED, false),
            isInLocalPreview = prefs.getBoolean(KEY_LOCAL_PREVIEW, false),
            textSize = textSize,
            layoutDirection = direction,
            freeWindowStartMillis = windowStart
        )
    }

    fun confirmAgeAndEnterPreview() {
        prefs.edit()
            .putBoolean(KEY_AGE_CONFIRMED, true)
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .putBoolean(KEY_LOCAL_PREVIEW, true)
            .apply()
        _preferences.value = readFromPrefs()
    }

    fun leavePreviewToWelcome() {
        prefs.edit()
            .putBoolean(KEY_LOCAL_PREVIEW, false)
            .apply()
        _preferences.value = readFromPrefs()
    }

    fun setTextSize(preference: TextSizePreference) {
        prefs.edit().putString(KEY_TEXT_SIZE, preference.name).apply()
        _preferences.value = readFromPrefs()
    }

    fun setLayoutDirection(preference: LayoutDirectionPreference) {
        prefs.edit().putString(KEY_DIRECTION, preference.name).apply()
        _preferences.value = readFromPrefs()
    }

    fun recordFirstMessageWindowStart(nowMillis: Long) {
        val existing = _preferences.value.freeWindowStartMillis
        val elapsed = existing?.let { nowMillis - it } ?: Long.MAX_VALUE
        if (existing == null || elapsed >= UsageWindowCalculator.RESET_CYCLE_MS) {
            prefs.edit().putLong(KEY_WINDOW_START, nowMillis).apply()
            _preferences.value = readFromPrefs()
        }
    }

    fun resetPreviewTimer() {
        prefs.edit().remove(KEY_WINDOW_START).apply()
        _preferences.value = readFromPrefs()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        _preferences.value = readFromPrefs()
    }

    companion object {
        private const val PREFS_NAME = "mordence_ai_prefs"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_AGE_CONFIRMED = "age_18_confirmed"
        private const val KEY_LOCAL_PREVIEW = "local_preview_active"
        private const val KEY_TEXT_SIZE = "text_size"
        private const val KEY_DIRECTION = "layout_direction"
        private const val KEY_WINDOW_START = "free_window_start_ms"
    }
}
