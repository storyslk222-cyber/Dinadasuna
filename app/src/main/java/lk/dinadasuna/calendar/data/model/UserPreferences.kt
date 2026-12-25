package lk.dinadasuna.calendar.data.model

data class UserPreferences(
    val language: AppLanguage = AppLanguage.SINHALA,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPreset: AccentPreset = AccentPreset.DYNAMIC_MONTHLY,
    val showMonthlyPhotos: Boolean = true,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val firstDayOfWeek: FirstDayOfWeekOption = FirstDayOfWeekOption.SUNDAY,
    val visibleHolidayCategories: Set<HolidayClassification> = HolidayClassification.entries.toSet(),
    val eventRemindersEnabled: Boolean = true,
    val birthdayRemindersEnabled: Boolean = true,
    val anniversaryRemindersEnabled: Boolean = true,
    val poyaRemindersEnabled: Boolean = true,
    val holidayRemindersEnabled: Boolean = true,
    val dailyReminderHour: Int = 7,
    val dailyReminderMinute: Int = 30
)
