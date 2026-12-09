package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.core.CoreLockBaseline
import com.example.core.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyMasterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "study_master_prefs"
)

data class AppSettingsState(
    val activeProfileId: Long = -1L,
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val parentPinHash: String = "",
    val parentNotifyExams: Boolean = true,
    val parentNotifyWeekly: Boolean = true
)

class AppPreferencesStore(private val context: Context) {
    private object Keys {
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val PARENT_NOTIFY_EXAMS = booleanPreferencesKey("parent_notify_exams")
        val PARENT_NOTIFY_WEEKLY = booleanPreferencesKey("parent_notify_weekly")
    }

    val settingsFlow: Flow<AppSettingsState> = context.studyMasterDataStore.data.map { prefs ->
        AppSettingsState(
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: -1L,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE] ?: "en"),
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: "LIGHT"),
            parentPinHash = prefs[Keys.PARENT_PIN_HASH] ?: "",
            parentNotifyExams = prefs[Keys.PARENT_NOTIFY_EXAMS] ?: true,
            parentNotifyWeekly = prefs[Keys.PARENT_NOTIFY_WEEKLY] ?: true
        )
    }

    suspend fun setActiveProfile(profileId: Long, markOnboarded: Boolean = true) {
        context.studyMasterDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE_ID] = profileId
            if (markOnboarded) prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.studyMasterDataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.studyMasterDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setParentPin(pin: String) {
        val hash = hashPin(pin)
        context.studyMasterDataStore.edit { it[Keys.PARENT_PIN_HASH] = hash }
    }

    fun verifyPin(pin: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return false
        return hashPin(pin) == storedHash
    }

    suspend fun setParentNotifyExams(enabled: Boolean) {
        context.studyMasterDataStore.edit { it[Keys.PARENT_NOTIFY_EXAMS] = enabled }
    }

    suspend fun setParentNotifyWeekly(enabled: Boolean) {
        context.studyMasterDataStore.edit { it[Keys.PARENT_NOTIFY_WEEKLY] = enabled }
    }

    private fun hashPin(pin: String): String =
        CoreLockBaseline.sha256("study_master_parent_salt_v1:$pin")
}
