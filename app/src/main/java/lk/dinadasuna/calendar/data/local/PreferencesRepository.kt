package lk.dinadasuna.calendar.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import lk.dinadasuna.calendar.data.model.AccentPreset
import lk.dinadasuna.calendar.data.model.AppLanguage
import lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption
import lk.dinadasuna.calendar.data.model.FontScaleOption
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.ThemeMode
import lk.dinadasuna.calendar.data.model.UserPreferences

private val Context.dinadasunaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dinadasuna_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val SHOW_MONTHLY_PHOTOS = booleanPreferencesKey("show_monthly_photos")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        val HOLIDAY_FILTERS = stringSetPreferencesKey("holiday_filters")
        val EVENT_REMINDERS = booleanPreferencesKey("event_reminders")
        val BIRTHDAY_REMINDERS = booleanPreferencesKey("birthday_reminders")
        val ANNIVERSARY_REMINDERS = booleanPreferencesKey("anniversary_reminders")
        val POYA_REMINDERS = booleanPreferencesKey("poya_reminders")
        val HOLIDAY_REMINDERS = booleanPreferencesKey("holiday_reminders")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dinadasunaDataStore.data.map { prefs ->
        val filters = prefs[Keys.HOLIDAY_FILTERS]?.mapNotNull { name ->
            HolidayClassification.entries.firstOrNull { it.name == name }
        }?.toSet() ?: HolidayClassification.entries.toSet()

        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
                ?: ThemeMode.SYSTEM,
            accentPreset = AccentPreset.entries.firstOrNull { it.name == prefs[Keys.ACCENT_PRESET] }
                ?: AccentPreset.DYNAMIC_MONTHLY,
            showMonthlyPhotos = prefs[Keys.SHOW_MONTHLY_PHOTOS] ?: true,
            fontScale = FontScaleOption.entries.firstOrNull { it.name == prefs[Keys.FONT_SCALE] }
                ?: FontScaleOption.NORMAL,
            firstDayOfWeek = FirstDayOfWeekOption.entries.firstOrNull {
                it.name == prefs[Keys.FIRST_DAY_OF_WEEK]
            } ?: FirstDayOfWeekOption.SUNDAY,
            visibleHolidayCategories = filters,
            eventRemindersEnabled = prefs[Keys.EVENT_REMINDERS] ?: true,
            birthdayRemindersEnabled = prefs[Keys.BIRTHDAY_REMINDERS] ?: true,
            anniversaryRemindersEnabled = prefs[Keys.ANNIVERSARY_REMINDERS] ?: true,
            poyaRemindersEnabled = prefs[Keys.POYA_REMINDERS] ?: true,
            holidayRemindersEnabled = prefs[Keys.HOLIDAY_REMINDERS] ?: true,
            dailyReminderHour = prefs[Keys.DAILY_REMINDER_HOUR] ?: 7,
            dailyReminderMinute = prefs[Keys.DAILY_REMINDER_MINUTE] ?: 30
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.dinadasunaDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dinadasunaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.dinadasunaDataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setShowMonthlyPhotos(enabled: Boolean) {
        context.dinadasunaDataStore.edit { it[Keys.SHOW_MONTHLY_PHOTOS] = enabled }
    }

    suspend fun setFontScale(scale: FontScaleOption) {
        context.dinadasunaDataStore.edit { it[Keys.FONT_SCALE] = scale.name }
    }

    suspend fun setFirstDayOfWeek(option: FirstDayOfWeekOption) {
        context.dinadasunaDataStore.edit { it[Keys.FIRST_DAY_OF_WEEK] = option.name }
    }

    suspend fun toggleHolidayCategory(category: HolidayClassification) {
        context.dinadasunaDataStore.edit { prefs ->
            val current = prefs[Keys.HOLIDAY_FILTERS]?.toMutableSet()
                ?: HolidayClassification.entries.map { it.name }.toMutableSet()
            if (category.name in current) {
                current.remove(category.name)
            } else {
                current.add(category.name)
            }
            prefs[Keys.HOLIDAY_FILTERS] = current
        }
    }

    suspend fun setReminderPreference(
        eventEnabled: Boolean? = null,
        birthdayEnabled: Boolean? = null,
        anniversaryEnabled: Boolean? = null,
        poyaEnabled: Boolean? = null,
        holidayEnabled: Boolean? = null,
        hour: Int? = null,
        minute: Int? = null
    ) {
        context.dinadasunaDataStore.edit { prefs ->
            eventEnabled?.let { prefs[Keys.EVENT_REMINDERS] = it }
            birthdayEnabled?.let { prefs[Keys.BIRTHDAY_REMINDERS] = it }
            anniversaryEnabled?.let { prefs[Keys.ANNIVERSARY_REMINDERS] = it }
            poyaEnabled?.let { prefs[Keys.POYA_REMINDERS] = it }
            holidayEnabled?.let { prefs[Keys.HOLIDAY_REMINDERS] = it }
            hour?.let { prefs[Keys.DAILY_REMINDER_HOUR] = it.coerceIn(0, 23) }
            minute?.let { prefs[Keys.DAILY_REMINDER_MINUTE] = it.coerceIn(0, 59) }
        }
    }
}
