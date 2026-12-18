package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.HunterThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hunter_prefs")

data class XpRewardConfig(
    val workoutReward: Int = 50,
    val dailyMealsReward: Int = 20,
    val proteinTargetReward: Int = 30,
    val hydrationReward: Int = 10,
    val weeklyChallengeReward: Int = 100
)

data class AppPreferences(
    val themeId: HunterThemeId = HunterThemeId.SHADOW_HUNTER,
    val isDarkMode: Boolean = true,
    val activeProfileId: String = "local_hunter",
    val isSignedIn: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val isDemoMode: Boolean = false,
    val aiPrivacyShareLogs: Boolean = true,
    val aiPhotoUploadConsent: Boolean = false,
    val cloudUserUid: String = "",
    val cloudUserEmail: String = "",
    val lastCloudSyncMs: Long = 0L,
    val xpConfig: XpRewardConfig = XpRewardConfig(),
    val notificationsEnabled: Boolean = false,
    val mealReminders: Boolean = true,
    val waterReminders: Boolean = true,
    val workoutReminders: Boolean = true,
    val questReminders: Boolean = true,
    val restDayReminders: Boolean = true,
    val weeklyReportReminders: Boolean = true,
    val achievementReminders: Boolean = true,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val HAS_ONBOARDED = booleanPreferencesKey("has_onboarded")
        val IS_DEMO_MODE = booleanPreferencesKey("is_demo_mode")
        val AI_PRIVACY_SHARE_LOGS = booleanPreferencesKey("ai_privacy_share_logs")
        val AI_PHOTO_CONSENT = booleanPreferencesKey("ai_photo_upload_consent")
        val CLOUD_USER_UID = stringPreferencesKey("cloud_user_uid")
        val CLOUD_USER_EMAIL = stringPreferencesKey("cloud_user_email")
        val LAST_CLOUD_SYNC_MS = longPreferencesKey("last_cloud_sync_ms")
        val XP_WORKOUT = intPreferencesKey("xp_workout_reward")
        val XP_MEALS = intPreferencesKey("xp_meals_reward")
        val XP_PROTEIN = intPreferencesKey("xp_protein_reward")
        val XP_HYDRATION = intPreferencesKey("xp_hydration_reward")
        val XP_WEEKLY = intPreferencesKey("xp_weekly_reward")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MEAL_REMINDERS = booleanPreferencesKey("meal_reminders")
        val WATER_REMINDERS = booleanPreferencesKey("water_reminders")
        val WORKOUT_REMINDERS = booleanPreferencesKey("workout_reminders")
        val QUEST_REMINDERS = booleanPreferencesKey("quest_reminders")
        val REST_DAY_REMINDERS = booleanPreferencesKey("rest_day_reminders")
        val WEEKLY_REPORT_REMINDERS = booleanPreferencesKey("weekly_report_reminders")
        val ACHIEVEMENT_REMINDERS = booleanPreferencesKey("achievement_reminders")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_ID] ?: HunterThemeId.SHADOW_HUNTER.name
        val theme = HunterThemeId.entries.firstOrNull { it.name == themeName }
            ?: HunterThemeId.SHADOW_HUNTER
        AppPreferences(
            themeId = theme,
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: "local_hunter",
            isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
            hasCompletedOnboarding = prefs[Keys.HAS_ONBOARDED] ?: false,
            isDemoMode = prefs[Keys.IS_DEMO_MODE] ?: false,
            aiPrivacyShareLogs = prefs[Keys.AI_PRIVACY_SHARE_LOGS] ?: true,
            aiPhotoUploadConsent = prefs[Keys.AI_PHOTO_CONSENT] ?: false,
            cloudUserUid = prefs[Keys.CLOUD_USER_UID] ?: "",
            cloudUserEmail = prefs[Keys.CLOUD_USER_EMAIL] ?: "",
            lastCloudSyncMs = prefs[Keys.LAST_CLOUD_SYNC_MS] ?: 0L,
            xpConfig = XpRewardConfig(
                workoutReward = prefs[Keys.XP_WORKOUT] ?: 50,
                dailyMealsReward = prefs[Keys.XP_MEALS] ?: 20,
                proteinTargetReward = prefs[Keys.XP_PROTEIN] ?: 30,
                hydrationReward = prefs[Keys.XP_HYDRATION] ?: 10,
                weeklyChallengeReward = prefs[Keys.XP_WEEKLY] ?: 100
            ),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            mealReminders = prefs[Keys.MEAL_REMINDERS] ?: true,
            waterReminders = prefs[Keys.WATER_REMINDERS] ?: true,
            workoutReminders = prefs[Keys.WORKOUT_REMINDERS] ?: true,
            questReminders = prefs[Keys.QUEST_REMINDERS] ?: true,
            restDayReminders = prefs[Keys.REST_DAY_REMINDERS] ?: true,
            weeklyReportReminders = prefs[Keys.WEEKLY_REPORT_REMINDERS] ?: true,
            achievementReminders = prefs[Keys.ACHIEVEMENT_REMINDERS] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 8,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    suspend fun setTheme(themeId: HunterThemeId) {
        context.dataStore.edit { it[Keys.THEME_ID] = themeId.name }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_MODE] = isDark }
    }

    suspend fun setSessionState(
        isSignedIn: Boolean,
        hasOnboarded: Boolean,
        profileId: String = "local_hunter",
        isDemoMode: Boolean = false
    ) {
        context.dataStore.edit {
            it[Keys.IS_SIGNED_IN] = isSignedIn
            it[Keys.HAS_ONBOARDED] = hasOnboarded
            it[Keys.ACTIVE_PROFILE_ID] = profileId
            it[Keys.IS_DEMO_MODE] = isDemoMode
        }
    }

    suspend fun setCloudAccountState(uid: String, email: String, lastSyncMs: Long? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CLOUD_USER_UID] = uid
            prefs[Keys.CLOUD_USER_EMAIL] = email
            if (lastSyncMs != null) prefs[Keys.LAST_CLOUD_SYNC_MS] = lastSyncMs
        }
    }

    suspend fun setLastCloudSyncMs(timestampMs: Long) {
        context.dataStore.edit { it[Keys.LAST_CLOUD_SYNC_MS] = timestampMs }
    }

    suspend fun setAiPrivacyShareLogs(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AI_PRIVACY_SHARE_LOGS] = enabled }
    }

    suspend fun setAiPhotoUploadConsent(granted: Boolean) {
        context.dataStore.edit { it[Keys.AI_PHOTO_CONSENT] = granted }
    }

    suspend fun updateXpConfig(config: XpRewardConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.XP_WORKOUT] = config.workoutReward.coerceIn(10, 500)
            prefs[Keys.XP_MEALS] = config.dailyMealsReward.coerceIn(5, 200)
            prefs[Keys.XP_PROTEIN] = config.proteinTargetReward.coerceIn(5, 300)
            prefs[Keys.XP_HYDRATION] = config.hydrationReward.coerceIn(5, 150)
            prefs[Keys.XP_WEEKLY] = config.weeklyChallengeReward.coerceIn(20, 1000)
        }
    }

    suspend fun updateNotificationSettings(
        enabled: Boolean? = null,
        meal: Boolean? = null,
        water: Boolean? = null,
        workout: Boolean? = null,
        quest: Boolean? = null,
        restDay: Boolean? = null,
        weeklyReport: Boolean? = null,
        achievement: Boolean? = null,
        hour: Int? = null,
        minute: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.NOTIFICATIONS_ENABLED] = it }
            meal?.let { prefs[Keys.MEAL_REMINDERS] = it }
            water?.let { prefs[Keys.WATER_REMINDERS] = it }
            workout?.let { prefs[Keys.WORKOUT_REMINDERS] = it }
            quest?.let { prefs[Keys.QUEST_REMINDERS] = it }
            restDay?.let { prefs[Keys.REST_DAY_REMINDERS] = it }
            weeklyReport?.let { prefs[Keys.WEEKLY_REPORT_REMINDERS] = it }
            achievement?.let { prefs[Keys.ACHIEVEMENT_REMINDERS] = it }
            hour?.let { prefs[Keys.REMINDER_HOUR] = it.coerceIn(0, 23) }
            minute?.let { prefs[Keys.REMINDER_MINUTE] = it.coerceIn(0, 59) }
        }
    }

    suspend fun clearAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
