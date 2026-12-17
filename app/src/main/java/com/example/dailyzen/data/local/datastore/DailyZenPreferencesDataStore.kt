package com.example.dailyzen.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.ReflectionPromptConfig
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyZenPreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    private val safeData: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    override fun observeOnboardingAnswers(): Flow<OnboardingAnswers> =
        safeData.map { it.toOnboardingAnswers() }

    override fun observeUserSettings(): Flow<UserSettings> =
        safeData.map { it.toUserSettings() }

    override fun observeReflectionPromptConfig(): Flow<ReflectionPromptConfig> =
        safeData.map { it.toReflectionPromptConfig() }

    override suspend fun saveOnboardingAnswers(answers: OnboardingAnswers) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = answers.completed
            prefs[Keys.ONBOARDING_DISPLAY_NAME] = answers.displayName
            prefs[Keys.ONBOARDING_DISTRACTIONS] = answers.primaryDistractions
            prefs[Keys.ONBOARDING_SCREEN_TIME_HOURS] = answers.dailyScreenTimeHours
            prefs[Keys.ONBOARDING_FOCUS_GOAL_MINUTES] = answers.dailyFocusGoalMinutes
            prefs[Keys.ONBOARDING_DEFAULT_FOCUS_MINUTES] = answers.defaultFocusDurationMinutes
            prefs[Keys.ONBOARDING_STARTER_HABITS] = answers.selectedStarterHabits
            prefs[Keys.ONBOARDING_REFLECTION_REMINDER] = answers.reflectionReminderEnabled
        }
    }

    override suspend fun updateUserSettings(transform: (UserSettings) -> UserSettings) {
        dataStore.edit { prefs ->
            val updated = transform(prefs.toUserSettings())
            prefs[Keys.SETTINGS_DISPLAY_NAME] = updated.displayName
            prefs[Keys.SETTINGS_DAILY_FOCUS_GOAL] = updated.dailyFocusGoalMinutes.coerceAtLeast(1)
            prefs[Keys.SETTINGS_FOCUS_DURATION] = updated.focusDurationMinutes.coerceAtLeast(1)
            prefs[Keys.SETTINGS_SHORT_BREAK] = updated.shortBreakMinutes.coerceAtLeast(1)
            prefs[Keys.SETTINGS_LONG_BREAK] = updated.longBreakMinutes.coerceAtLeast(1)
            prefs[Keys.SETTINGS_PLAIN_MIDNIGHT] = updated.plainMidnightBackground
            prefs[Keys.SETTINGS_REDUCE_MOTION] = updated.reduceMotion
            prefs[Keys.SETTINGS_DND] = updated.doNotDisturbEnabled
            prefs[Keys.SETTINGS_ALWAYS_ON] = updated.alwaysOnDisplayEnabled
            prefs[Keys.SETTINGS_REMINDER_ENABLED] = updated.dailyReflectionReminderEnabled
            prefs[Keys.SETTINGS_REMINDER_TIME] = updated.dailyReflectionReminderTime
        }
    }

    override suspend fun updateReflectionPromptConfig(config: ReflectionPromptConfig) {
        dataStore.edit { prefs ->
            val current = prefs.toReflectionPromptConfig()
            val sanitizedMorning = config.morningPrompts
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { current.morningPrompts }
            val sanitizedEvening = config.eveningPrompts
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { current.eveningPrompts }

            prefs[Keys.PROMPTS_MORNING] = encodeStringList(sanitizedMorning)
            prefs[Keys.PROMPTS_EVENING] = encodeStringList(sanitizedEvening)
        }
    }

    private fun Preferences.toOnboardingAnswers(): OnboardingAnswers =
        OnboardingAnswers(
            completed = this[Keys.ONBOARDING_COMPLETED] ?: false,
            displayName = this[Keys.ONBOARDING_DISPLAY_NAME] ?: "",
            primaryDistractions = this[Keys.ONBOARDING_DISTRACTIONS] ?: emptySet(),
            dailyScreenTimeHours = this[Keys.ONBOARDING_SCREEN_TIME_HOURS] ?: 4f,
            dailyFocusGoalMinutes = this[Keys.ONBOARDING_FOCUS_GOAL_MINUTES] ?: 50,
            defaultFocusDurationMinutes = this[Keys.ONBOARDING_DEFAULT_FOCUS_MINUTES] ?: 25,
            selectedStarterHabits = this[Keys.ONBOARDING_STARTER_HABITS] ?: emptySet(),
            reflectionReminderEnabled = this[Keys.ONBOARDING_REFLECTION_REMINDER] ?: false
        )

    private fun Preferences.toUserSettings(): UserSettings =
        UserSettings(
            displayName = this[Keys.SETTINGS_DISPLAY_NAME] ?: "",
            dailyFocusGoalMinutes = this[Keys.SETTINGS_DAILY_FOCUS_GOAL]
                ?: this[Keys.ONBOARDING_FOCUS_GOAL_MINUTES]
                ?: 50,
            focusDurationMinutes = this[Keys.SETTINGS_FOCUS_DURATION] ?: 25,
            shortBreakMinutes = this[Keys.SETTINGS_SHORT_BREAK] ?: 5,
            longBreakMinutes = this[Keys.SETTINGS_LONG_BREAK] ?: 15,
            plainMidnightBackground = this[Keys.SETTINGS_PLAIN_MIDNIGHT] ?: false,
            reduceMotion = this[Keys.SETTINGS_REDUCE_MOTION] ?: false,
            doNotDisturbEnabled = this[Keys.SETTINGS_DND] ?: false,
            alwaysOnDisplayEnabled = this[Keys.SETTINGS_ALWAYS_ON] ?: false,
            dailyReflectionReminderEnabled = this[Keys.SETTINGS_REMINDER_ENABLED] ?: false,
            dailyReflectionReminderTime = this[Keys.SETTINGS_REMINDER_TIME] ?: "20:00"
        )

    private fun Preferences.toReflectionPromptConfig(): ReflectionPromptConfig {
        val morning = this[Keys.PROMPTS_MORNING]
            ?.let(::decodeStringList)
            ?.takeIf { it.isNotEmpty() }
            ?: ReflectionPromptConfig.DEFAULT_MORNING_PROMPTS
        val evening = this[Keys.PROMPTS_EVENING]
            ?.let(::decodeStringList)
            ?.takeIf { it.isNotEmpty() }
            ?: ReflectionPromptConfig.DEFAULT_EVENING_PROMPTS
        return ReflectionPromptConfig(
            morningPrompts = morning,
            eveningPrompts = evening
        )
    }

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ONBOARDING_DISPLAY_NAME = stringPreferencesKey("onboarding_display_name")
        val ONBOARDING_DISTRACTIONS = stringSetPreferencesKey("onboarding_distractions")
        val ONBOARDING_SCREEN_TIME_HOURS = floatPreferencesKey("onboarding_screen_time_hours")
        val ONBOARDING_FOCUS_GOAL_MINUTES = intPreferencesKey("onboarding_focus_goal_minutes")
        val ONBOARDING_DEFAULT_FOCUS_MINUTES = intPreferencesKey("onboarding_default_focus_minutes")
        val ONBOARDING_STARTER_HABITS = stringSetPreferencesKey("onboarding_starter_habits")
        val ONBOARDING_REFLECTION_REMINDER = booleanPreferencesKey("onboarding_reflection_reminder")

        val SETTINGS_DISPLAY_NAME = stringPreferencesKey("settings_display_name")
        val SETTINGS_DAILY_FOCUS_GOAL = intPreferencesKey("settings_daily_focus_goal")
        val SETTINGS_FOCUS_DURATION = intPreferencesKey("settings_focus_duration")
        val SETTINGS_SHORT_BREAK = intPreferencesKey("settings_short_break")
        val SETTINGS_LONG_BREAK = intPreferencesKey("settings_long_break")
        val SETTINGS_PLAIN_MIDNIGHT = booleanPreferencesKey("settings_plain_midnight")
        val SETTINGS_REDUCE_MOTION = booleanPreferencesKey("settings_reduce_motion")
        val SETTINGS_DND = booleanPreferencesKey("settings_dnd")
        val SETTINGS_ALWAYS_ON = booleanPreferencesKey("settings_always_on")
        val SETTINGS_REMINDER_ENABLED = booleanPreferencesKey("settings_reminder_enabled")
        val SETTINGS_REMINDER_TIME = stringPreferencesKey("settings_reminder_time")

        val PROMPTS_MORNING = stringPreferencesKey("prompts_morning")
        val PROMPTS_EVENING = stringPreferencesKey("prompts_evening")
    }

    companion object {
        private const val LIST_PREFIX = "LP1:"

        internal fun encodeStringList(items: List<String>): String =
            buildString {
                append(LIST_PREFIX)
                append(items.size)
                append(';')
                items.forEach { item ->
                    append(item.length)
                    append(':')
                    append(item)
                }
            }

        internal fun decodeStringList(raw: String): List<String> {
            if (!raw.startsWith(LIST_PREFIX)) return emptyList()
            var index = LIST_PREFIX.length
            val semi = raw.indexOf(';', startIndex = index)
            if (semi <= index) return emptyList()
            val count = raw.substring(index, semi).toIntOrNull() ?: return emptyList()
            index = semi + 1
            val result = ArrayList<String>(count)
            repeat(count) {
                val colon = raw.indexOf(':', startIndex = index)
                if (colon <= index) return emptyList()
                val len = raw.substring(index, colon).toIntOrNull() ?: return emptyList()
                val start = colon + 1
                val end = start + len
                if (end > raw.length) return emptyList()
                result.add(raw.substring(start, end))
                index = end
            }
            return result
        }
    }
}
