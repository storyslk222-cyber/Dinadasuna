package lk.dinadasuna.calendar.localization

import androidx.compose.runtime.staticCompositionLocalOf
import lk.dinadasuna.calendar.data.model.AccentPreset
import lk.dinadasuna.calendar.data.model.AppLanguage
import lk.dinadasuna.calendar.data.model.CalendarViewMode
import lk.dinadasuna.calendar.data.model.EventCategory
import lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption
import lk.dinadasuna.calendar.data.model.FontScaleOption
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.MoonPhaseType
import lk.dinadasuna.calendar.data.model.RecurrenceType
import lk.dinadasuna.calendar.data.model.ThemeMode
import java.time.DayOfWeek
import java.time.LocalDate

data class AppStrings(
    val language: AppLanguage,
    val appName: String,
    val appSubtitle: String,
    // Bottom navigation (Exact Sinhala labels specified in Master Prompt)
    val navCalendar: String,
    val navEvents: String,
    val navHolidays: String,
    val navReminders: String,
    val navSettings: String,
    // Common actions
    val today: String,
    val addEvent: String,
    val editEvent: String,
    val save: String,
    val cancel: String,
    val delete: String,
    val close: String,
    val search: String,
    val viewOnCalendar: String,
    val confirmDeleteTitle: String,
    val confirmDeleteMessage: String,
    val allDay: String,
    val startTime: String,
    val endTime: String,
    val dateLabel: String,
    val titleLabel: String,
    val notesLabel: String,
    val categoryLabel: String,
    val colorLabel: String,
    val recurrenceLabel: String,
    val customDaysInterval: String,
    val reminderLabel: String,
    val noReminder: String,
    val atTime: String,
    val minutesBefore: (Int) -> String,
    val oneHourBefore: String,
    val oneDayBefore: String,
    // Home & Calendar
    val nextPoyaTitle: String,
    val nextHolidayTitle: String,
    val todaysEventsTitle: String,
    val upcomingRemindersTitle: String,
    val selectedDateEventsTitle: String,
    val noEventsOnDate: String,
    val noUpcomingEvents: String,
    val inDays: (Long) -> String,
    val todayTag: String,
    val tomorrowTag: String,
    val unverifiedYearNotice: (Int) -> String,
    val jumpToMonthYear: String,
    val yearLabel: String,
    val monthLabel: String,
    val leapYearBadge: String,
    // Holidays & Lunar
    val tabAllHolidays: String,
    val tabPoyaLunar: String,
    val tabUpcoming: String,
    val searchHolidaysHint: String,
    val verifiedDataBadge: String,
    val officialSourcesTitle: String,
    val lastUpdatedLabel: String,
    val datasetVersionLabel: String,
    val slstTimeLabel: String,
    val poyaCalendarTitle: String,
    val moonPhasesTitle: String,
    val additionalPoyaTag: String,
    val noHolidaysMatch: String,
    val weekendBankNote: String,
    // Events
    val searchEventsHint: String,
    val allCategories: String,
    val eventTitleRequired: String,
    val eventSavedToast: String,
    val eventDeletedToast: String,
    // Reminders
    val remindersHeaderSubtitle: String,
    val notificationPermTitle: String,
    val notificationPermDesc: String,
    val grantPermission: String,
    val permissionGranted: String,
    val eventRemindersToggle: String,
    val birthdayRemindersToggle: String,
    val anniversaryRemindersToggle: String,
    val poyaRemindersToggle: String,
    val holidayRemindersToggle: String,
    val defaultAlertTimeLabel: String,
    val sendTestNotification: String,
    val testNotifSent: String,
    val scheduledUpcomingTitle: String,
    val rebootPreservedNote: String,
    // Settings
    val sectionPersonalization: String,
    val sectionCalendar: String,
    val sectionDataPrivacy: String,
    val sectionAbout: String,
    val settingLanguage: String,
    val settingAppearance: String,
    val settingMonthlyPhotos: String,
    val settingMonthlyPhotosDesc: String,
    val settingAccentColor: String,
    val settingFontSize: String,
    val settingFirstDayOfWeek: String,
    val settingTimeZone: String,
    val settingHolidayFilters: String,
    val settingNotifications: String,
    val settingBackupExport: String,
    val settingBackupImport: String,
    val settingHolidayUpdate: String,
    val settingPremiumTier: String,
    val settingPrivacyPolicy: String,
    val settingPhotoCredits: String,
    val settingAbout: String,
    val backupExportSuccess: String,
    val backupImportSuccess: (Int) -> String,
    val backupError: String,
    val holidayUpdateSuccess: (String) -> String,
    val holidayUpdateError: String,
    // Premium Architecture
    val freeTierTitle: String,
    val premiumTierTitle: String,
    val billingPreviewNotice: String,
    val freeFeatures: List<String>,
    val premiumFeatures: List<String>,
    // Privacy Policy
    val privacyPolicyBody: String,
    // About
    val aboutDescription: String
) {
    fun monthName(month: Int): String = when (language) {
        AppLanguage.SINHALA -> when (month) {
            1 -> "ජනවාරි"
            2 -> "පෙබරවාරි"
            3 -> "මාර්තු"
            4 -> "අප්‍රේල්"
            5 -> "මැයි"
            6 -> "ජූනි"
            7 -> "ජූලි"
            8 -> "අගෝස්තු"
            9 -> "සැප්තැම්බර්"
            10 -> "ඔක්තෝබර්"
            11 -> "නොවැම්බර්"
            else -> "දෙසැම්බර්"
        }
        AppLanguage.ENGLISH -> when (month) {
            1 -> "January"
            2 -> "February"
            3 -> "March"
            4 -> "April"
            5 -> "May"
            6 -> "June"
            7 -> "July"
            8 -> "August"
            9 -> "September"
            10 -> "October"
            11 -> "November"
            else -> "December"
        }
        AppLanguage.TAMIL -> when (month) {
            1 -> "ஜனவரி"
            2 -> "பெப்ரவரி"
            3 -> "மார்ச்"
            4 -> "ஏப்ரல்"
            5 -> "மே"
            6 -> "ஜூன்"
            7 -> "ஜூலை"
            8 -> "ஆகஸ்ட்"
            9 -> "செப்டம்பர்"
            10 -> "ஒக்டோபர்"
            11 -> "நவம்பர்"
            else -> "டிசம்பர்"
        }
    }

    fun shortDayOfWeek(day: DayOfWeek): String = when (language) {
        AppLanguage.SINHALA -> when (day) {
            DayOfWeek.SUNDAY -> "ඉරි"
            DayOfWeek.MONDAY -> "සඳු"
            DayOfWeek.TUESDAY -> "අඟ"
            DayOfWeek.WEDNESDAY -> "බදා"
            DayOfWeek.THURSDAY -> "බ්‍රහ"
            DayOfWeek.FRIDAY -> "සිකු"
            DayOfWeek.SATURDAY -> "සෙන"
        }
        AppLanguage.ENGLISH -> when (day) {
            DayOfWeek.SUNDAY -> "Sun"
            DayOfWeek.MONDAY -> "Mon"
            DayOfWeek.TUESDAY -> "Tue"
            DayOfWeek.WEDNESDAY -> "Wed"
            DayOfWeek.THURSDAY -> "Thu"
            DayOfWeek.FRIDAY -> "Fri"
            DayOfWeek.SATURDAY -> "Sat"
        }
        AppLanguage.TAMIL -> when (day) {
            DayOfWeek.SUNDAY -> "ஞா"
            DayOfWeek.MONDAY -> "தி"
            DayOfWeek.TUESDAY -> "செ"
            DayOfWeek.WEDNESDAY -> "பு"
            DayOfWeek.THURSDAY -> "வி"
            DayOfWeek.FRIDAY -> "வெ"
            DayOfWeek.SATURDAY -> "ச"
        }
    }

    fun fullDayOfWeek(day: DayOfWeek): String = when (language) {
        AppLanguage.SINHALA -> when (day) {
            DayOfWeek.SUNDAY -> "ඉරිදා"
            DayOfWeek.MONDAY -> "සඳුදා"
            DayOfWeek.TUESDAY -> "අඟහරුවාදා"
            DayOfWeek.WEDNESDAY -> "බදාදා"
            DayOfWeek.THURSDAY -> "බ්‍රහස්පතින්දා"
            DayOfWeek.FRIDAY -> "සිකුරාදා"
            DayOfWeek.SATURDAY -> "සෙනසුරාදා"
        }
        AppLanguage.ENGLISH -> when (day) {
            DayOfWeek.SUNDAY -> "Sunday"
            DayOfWeek.MONDAY -> "Monday"
            DayOfWeek.TUESDAY -> "Tuesday"
            DayOfWeek.WEDNESDAY -> "Wednesday"
            DayOfWeek.THURSDAY -> "Thursday"
            DayOfWeek.FRIDAY -> "Friday"
            DayOfWeek.SATURDAY -> "Saturday"
        }
        AppLanguage.TAMIL -> when (day) {
            DayOfWeek.SUNDAY -> "ஞாயிற்றுக்கிழமை"
            DayOfWeek.MONDAY -> "திங்கட்கிழமை"
            DayOfWeek.TUESDAY -> "செவ்வாய்க்கிழமை"
            DayOfWeek.WEDNESDAY -> "புதன்கிழமை"
            DayOfWeek.THURSDAY -> "வியாழக்கிழமை"
            DayOfWeek.FRIDAY -> "வெள்ளிக்கிழமை"
            DayOfWeek.SATURDAY -> "சனிக்கிழமை"
        }
    }

    fun formatDateFull(date: LocalDate): String = when (language) {
        AppLanguage.SINHALA -> "${date.year} ${monthName(date.monthValue)} ${date.dayOfMonth}, ${fullDayOfWeek(date.dayOfWeek)}"
        AppLanguage.ENGLISH -> "${fullDayOfWeek(date.dayOfWeek)}, ${date.dayOfMonth} ${monthName(date.monthValue)} ${date.year}"
        AppLanguage.TAMIL -> "${date.year} ${monthName(date.monthValue)} ${date.dayOfMonth}, ${fullDayOfWeek(date.dayOfWeek)}"
    }

    fun formatDateShort(date: LocalDate): String =
        "${date.dayOfMonth} ${monthName(date.monthValue)} ${date.year}"

    fun classificationLabel(classification: HolidayClassification): String = when (language) {
        AppLanguage.SINHALA -> when (classification) {
            HolidayClassification.PUBLIC -> "රජයේ නිවාඩු"
            HolidayClassification.BANK -> "බැංකු නිවාඩු"
            HolidayClassification.MERCANTILE -> "වෙළෙඳ නිවාඩු"
            HolidayClassification.POYA -> "පෝය දිනය"
            HolidayClassification.HINDU -> "හින්දු"
            HolidayClassification.MUSLIM -> "ඉස්ලාම්"
            HolidayClassification.CHRISTIAN -> "කිතුනු"
            HolidayClassification.NATIONAL -> "ජාතික"
        }
        AppLanguage.ENGLISH -> when (classification) {
            HolidayClassification.PUBLIC -> "Public"
            HolidayClassification.BANK -> "Bank"
            HolidayClassification.MERCANTILE -> "Mercantile"
            HolidayClassification.POYA -> "Poya Day"
            HolidayClassification.HINDU -> "Hindu"
            HolidayClassification.MUSLIM -> "Muslim"
            HolidayClassification.CHRISTIAN -> "Christian"
            HolidayClassification.NATIONAL -> "National"
        }
        AppLanguage.TAMIL -> when (classification) {
            HolidayClassification.PUBLIC -> "அரச விடுமுறை"
            HolidayClassification.BANK -> "வங்கி விடுமுறை"
            HolidayClassification.MERCANTILE -> "வர்த்தக விடுமுறை"
            HolidayClassification.POYA -> "பௌர்ணமி"
            HolidayClassification.HINDU -> "இந்து"
            HolidayClassification.MUSLIM -> "இஸ்லாம்"
            HolidayClassification.CHRISTIAN -> "கிறிஸ்தவ"
            HolidayClassification.NATIONAL -> "தேசிய"
        }
    }

    fun moonPhaseLabel(phase: MoonPhaseType): String = when (language) {
        AppLanguage.SINHALA -> when (phase) {
            MoonPhaseType.FULL_MOON -> "පුර පසළොස්වක (පූර්ණ චන්ද්‍රයා)"
            MoonPhaseType.NEW_MOON -> "අමාවක (නව සඳ)"
            MoonPhaseType.FIRST_QUARTER -> "පුර අටවක (පළමු කාර්තුව)"
            MoonPhaseType.LAST_QUARTER -> "අව අටවක (අවසන් කාර්තුව)"
        }
        AppLanguage.ENGLISH -> when (phase) {
            MoonPhaseType.FULL_MOON -> "Full Moon"
            MoonPhaseType.NEW_MOON -> "New Moon"
            MoonPhaseType.FIRST_QUARTER -> "First Quarter"
            MoonPhaseType.LAST_QUARTER -> "Last Quarter"
        }
        AppLanguage.TAMIL -> when (phase) {
            MoonPhaseType.FULL_MOON -> "பௌர்ணமி (முழு நிலவு)"
            MoonPhaseType.NEW_MOON -> "அமாவாசை (புது நிலவு)"
            MoonPhaseType.FIRST_QUARTER -> "வளர்பிறை அஷ்டமி"
            MoonPhaseType.LAST_QUARTER -> "தேய்பிறை அஷ்டமி"
        }
    }

    fun eventCategoryLabel(category: EventCategory): String = when (language) {
        AppLanguage.SINHALA -> when (category) {
            EventCategory.PERSONAL -> "පෞද්ගලික"
            EventCategory.BIRTHDAY -> "උපන්දිනය"
            EventCategory.ANNIVERSARY -> "සංවත්සරය"
            EventCategory.APPOINTMENT -> "හමුවීම"
            EventCategory.WORK -> "රාජකාරි"
            EventCategory.TASK -> "කාර්යය"
            EventCategory.NOTE -> "සටහන"
        }
        AppLanguage.ENGLISH -> when (category) {
            EventCategory.PERSONAL -> "Personal"
            EventCategory.BIRTHDAY -> "Birthday"
            EventCategory.ANNIVERSARY -> "Anniversary"
            EventCategory.APPOINTMENT -> "Appointment"
            EventCategory.WORK -> "Work"
            EventCategory.TASK -> "Task"
            EventCategory.NOTE -> "Note"
        }
        AppLanguage.TAMIL -> when (category) {
            EventCategory.PERSONAL -> "தனிப்பட்ட"
            EventCategory.BIRTHDAY -> "பிறந்தநாள்"
            EventCategory.ANNIVERSARY -> "ஆண்டுவிழா"
            EventCategory.APPOINTMENT -> "சந்திப்பு"
            EventCategory.WORK -> "வேலை"
            EventCategory.TASK -> "பணி"
            EventCategory.NOTE -> "குறிப்பு"
        }
    }

    fun recurrenceLabel(type: RecurrenceType): String = when (language) {
        AppLanguage.SINHALA -> when (type) {
            RecurrenceType.NONE -> "නැවත සිදු නොවේ"
            RecurrenceType.DAILY -> "දිනපතා"
            RecurrenceType.WEEKLY -> "සතිපතා"
            RecurrenceType.MONTHLY -> "මාසිකව"
            RecurrenceType.YEARLY -> "වාර්ෂිකව"
            RecurrenceType.CUSTOM_DAYS -> "අභිරුචි දින ගණනකට"
        }
        AppLanguage.ENGLISH -> when (type) {
            RecurrenceType.NONE -> "Does not repeat"
            RecurrenceType.DAILY -> "Daily"
            RecurrenceType.WEEKLY -> "Weekly"
            RecurrenceType.MONTHLY -> "Monthly"
            RecurrenceType.YEARLY -> "Yearly"
            RecurrenceType.CUSTOM_DAYS -> "Custom (every N days)"
        }
        AppLanguage.TAMIL -> when (type) {
            RecurrenceType.NONE -> "மீண்டும் நிகழாது"
            RecurrenceType.DAILY -> "தினசரி"
            RecurrenceType.WEEKLY -> "வாராந்திர"
            RecurrenceType.MONTHLY -> "மாதாந்திர"
            RecurrenceType.YEARLY -> "வருடாந்திர"
            RecurrenceType.CUSTOM_DAYS -> "தனிப்பயன் நாட்கள்"
        }
    }

    fun calendarViewLabel(mode: CalendarViewMode): String = when (language) {
        AppLanguage.SINHALA -> when (mode) {
            CalendarViewMode.MONTHLY -> "මාසික"
            CalendarViewMode.WEEKLY -> "සතිපතා"
            CalendarViewMode.DAILY -> "දෛනික"
            CalendarViewMode.ANNUAL -> "වාර්ෂික"
        }
        AppLanguage.ENGLISH -> when (mode) {
            CalendarViewMode.MONTHLY -> "Month"
            CalendarViewMode.WEEKLY -> "Week"
            CalendarViewMode.DAILY -> "Day"
            CalendarViewMode.ANNUAL -> "Year"
        }
        AppLanguage.TAMIL -> when (mode) {
            CalendarViewMode.MONTHLY -> "மாதம்"
            CalendarViewMode.WEEKLY -> "வாரம்"
            CalendarViewMode.DAILY -> "நாள்"
            CalendarViewMode.ANNUAL -> "ஆண்டு"
        }
    }

    fun themeModeLabel(mode: ThemeMode): String = when (language) {
        AppLanguage.SINHALA -> when (mode) {
            ThemeMode.SYSTEM -> "පද්ධති තේමාව"
            ThemeMode.LIGHT -> "ආලෝක මාදිලිය"
            ThemeMode.DARK -> "අඳුරු මාදිලිය"
        }
        AppLanguage.ENGLISH -> when (mode) {
            ThemeMode.SYSTEM -> "System Default"
            ThemeMode.LIGHT -> "Light Mode"
            ThemeMode.DARK -> "Dark Mode"
        }
        AppLanguage.TAMIL -> when (mode) {
            ThemeMode.SYSTEM -> "கணினி இயல்பு"
            ThemeMode.LIGHT -> "ஒளி பயன்முறை"
            ThemeMode.DARK -> "இருண்ட பயன்முறை"
        }
    }

    fun accentLabel(preset: AccentPreset): String = when (language) {
        AppLanguage.SINHALA -> when (preset) {
            AccentPreset.DYNAMIC_MONTHLY -> "මාසික ස්වයංක්‍රීය වර්ණ"
            AccentPreset.CEYLON_EMERALD -> "ලංකා මරකත කොළ"
            AccentPreset.KANDYAN_GOLD -> "මහනුවර රන්වන්"
            AccentPreset.OCEAN_SAPPHIRE -> "සාගර නිල්මැණික්"
            AccentPreset.LOTUS_CRIMSON -> "නෙළුම් රක්ත"
        }
        AppLanguage.ENGLISH -> when (preset) {
            AccentPreset.DYNAMIC_MONTHLY -> "Dynamic Monthly Theme"
            AccentPreset.CEYLON_EMERALD -> "Ceylon Emerald"
            AccentPreset.KANDYAN_GOLD -> "Kandyan Gold"
            AccentPreset.OCEAN_SAPPHIRE -> "Ocean Sapphire"
            AccentPreset.LOTUS_CRIMSON -> "Lotus Crimson"
        }
        AppLanguage.TAMIL -> when (preset) {
            AccentPreset.DYNAMIC_MONTHLY -> "மாதாந்த தானியங்கி நிறம்"
            AccentPreset.CEYLON_EMERALD -> "இலங்கை மரகத பச்சை"
            AccentPreset.KANDYAN_GOLD -> "கண்டி தங்கம்"
            AccentPreset.OCEAN_SAPPHIRE -> "கடல் நீலம்"
            AccentPreset.LOTUS_CRIMSON -> "தாமரை சிவப்பு"
        }
    }

    fun fontScaleLabel(scale: FontScaleOption): String = when (language) {
        AppLanguage.SINHALA -> when (scale) {
            FontScaleOption.SMALL -> "කුඩා"
            FontScaleOption.NORMAL -> "සාමාන්‍ය"
            FontScaleOption.LARGE -> "විශාල"
            FontScaleOption.EXTRA_LARGE -> "ඉතා විශාල"
        }
        AppLanguage.ENGLISH -> when (scale) {
            FontScaleOption.SMALL -> "Small"
            FontScaleOption.NORMAL -> "Normal"
            FontScaleOption.LARGE -> "Large"
            FontScaleOption.EXTRA_LARGE -> "Extra Large"
        }
        AppLanguage.TAMIL -> when (scale) {
            FontScaleOption.SMALL -> "சிறியது"
            FontScaleOption.NORMAL -> "சாதாரணம்"
            FontScaleOption.LARGE -> "பெரியது"
            FontScaleOption.EXTRA_LARGE -> "மிகப் பெரியது"
        }
    }

    fun firstDayLabel(opt: FirstDayOfWeekOption): String = when (opt) {
        FirstDayOfWeekOption.SUNDAY -> fullDayOfWeek(DayOfWeek.SUNDAY)
        FirstDayOfWeekOption.MONDAY -> fullDayOfWeek(DayOfWeek.MONDAY)
    }
}

object LocalizationProvider {
    fun getStrings(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.SINHALA -> sinhalaStrings
        AppLanguage.ENGLISH -> englishStrings
        AppLanguage.TAMIL -> tamilStrings
    }

    private val sinhalaStrings = AppStrings(
        language = AppLanguage.SINHALA,
        appName = "දිනදසුන",
        appSubtitle = "ශ්‍රී ලංකා ස්මාර්ට් දින දර්ශනය",
        navCalendar = "දිනදසුන",
        navEvents = "සිදුවීම්",
        navHolidays = "නිවාඩු දින",
        navReminders = "සිහි කැඳවීම්",
        navSettings = "සැකසුම්",
        today = "අද",
        addEvent = "සිදුවීමක් එක් කරන්න",
        editEvent = "සිදුවීම සංස්කරණය කරන්න",
        save = "සුරකින්න",
        cancel = "අවලංගු කරන්න",
        delete = "මකන්න",
        close = "වසන්න",
        search = "සොයන්න",
        viewOnCalendar = "දින දර්ශනයේ බලන්න",
        confirmDeleteTitle = "සිදුවීම මකා දමන්නද?",
        confirmDeleteMessage = "මෙම සිදුවීම ස්ථිරවම මකා දැමෙනු ඇත. මෙය ආපසු හැරවිය නොහැක.",
        allDay = "මුළු දිනයම",
        startTime = "ආරම්භක වේලාව",
        endTime = "අවසන් වේලාව",
        dateLabel = "දිනය",
        titleLabel = "මාතෘකාව",
        notesLabel = "සටහන්",
        categoryLabel = "ප්‍රවර්ගය",
        colorLabel = "වර්ණය",
        recurrenceLabel = "පුනරාවර්තනය",
        customDaysInterval = "දින ගණන (සෑම දින N කට වරක්)",
        reminderLabel = "සිහි කැඳවීම",
        noReminder = "සිහි කැඳවීමක් නැත",
        atTime = "නියමිත වේලාවට",
        minutesBefore = { "මිනිත්තු $it කට පෙර" },
        oneHourBefore = "පැය 1 කට පෙර",
        oneDayBefore = "දින 1 කට පෙර",
        nextPoyaTitle = "මීළඟ පෝය දිනය",
        nextHolidayTitle = "මීළඟ රජයේ නිවාඩුව",
        todaysEventsTitle = "අද දින සිදුවීම්",
        upcomingRemindersTitle = "ඉදිරි සිහි කැඳවීම්",
        selectedDateEventsTitle = "තෝරාගත් දිනයේ විස්තර",
        noEventsOnDate = "මෙම දිනයේ පෞද්ගලික සිදුවීම් නොමැත.",
        noUpcomingEvents = "ඉදිරි පෞද්ගලික සිදුවීම් නොමැත.",
        inDays = { "දින $it කින්" },
        todayTag = "අද",
        tomorrowTag = "හෙට",
        unverifiedYearNotice = { "$it වසර සඳහා නිල රජයේ ගැසට් නිවාඩු දත්ත තවමත් ප්‍රකාශයට පත් කර හෝ ආයාත කර නොමැත." },
        jumpToMonthYear = "මාසය සහ වසර තෝරන්න",
        yearLabel = "වසර",
        monthLabel = "මාසය",
        leapYearBadge = "අධික අවුරුද්ද",
        tabAllHolidays = "සියලු නිවාඩු",
        tabPoyaLunar = "පෝය සහ චන්ද්‍ර කලා",
        tabUpcoming = "ඉදිරි නිවාඩු",
        searchHolidaysHint = "නිවාඩු දින සොයන්න...",
        verifiedDataBadge = "නිල වශයෙන් සත්‍යාපිතයි",
        officialSourcesTitle = "නිල දත්ත මූලාශ්‍ර",
        lastUpdatedLabel = "අවසන් යාවත්කාලීනය",
        datasetVersionLabel = "දත්ත අනුවාදය",
        slstTimeLabel = "ශ්‍රී ලංකා සම්මත වේලාව (SLST UTC+05:30)",
        poyaCalendarTitle = "පුර පසළොස්වක පෝය දින දර්ශනය",
        moonPhasesTitle = "සත්‍යාපිත චන්ද්‍ර කලා (SLST)",
        additionalPoyaTag = "අතිරේක පෝය දිනය",
        noHolidaysMatch = "තෝරාගත් පෙරහන් වලට ගැළපෙන නිවාඩු දින නොමැත.",
        weekendBankNote = "සියලුම සෙනසුරාදා සහ ඉරිදා දිනයන් බැංකු නිවාඩු වේ.",
        searchEventsHint = "සිදුවීම් සොයන්න...",
        allCategories = "සියල්ල",
        eventTitleRequired = "කරුණාකර මාතෘකාවක් ඇතුළත් කරන්න",
        eventSavedToast = "සිදුවීම සුරැකිණි",
        eventDeletedToast = "සිදුවීම මකා දමන ලදී",
        remindersHeaderSubtitle = "පෝය, නිවාඩු දින සහ පෞද්ගලික සිදුවීම් සඳහා විශ්වාසනීය දැනුම්දීම් කළමනාකරණය කරන්න.",
        notificationPermTitle = "දැනුම්දීම් අවසරය අවශ්‍යයි",
        notificationPermDesc = "පෝය දින, උපන්දින සහ සිදුවීම් සිහි කැඳවීම් ලබා ගැනීමට දැනුම්දීම් අවසරය ලබා දෙන්න.",
        grantPermission = "අවසර දෙන්න",
        permissionGranted = "දැනුම්දීම් අවසරය සක්‍රීයයි",
        eventRemindersToggle = "පෞද්ගලික සිදුවීම් සිහි කැඳවීම්",
        birthdayRemindersToggle = "උපන්දින සිහි කැඳවීම්",
        anniversaryRemindersToggle = "සංවත්සර සිහි කැඳවීම්",
        poyaRemindersToggle = "පෝය දින සිහි කැඳවීම්",
        holidayRemindersToggle = "රජයේ නිවාඩු දින සිහි කැඳවීම්",
        defaultAlertTimeLabel = "පෝය සහ නිවාඩු දැනුම්දීම් වේලාව",
        sendTestNotification = "පරීක්ෂණ දැනුම්දීමක් යවන්න",
        testNotifSent = "පරීක්ෂණ දැනුම්දීම යවන ලදී",
        scheduledUpcomingTitle = "ඉදිරි ක්‍රියාකාරී සිහි කැඳවීම්",
        rebootPreservedNote = "දුරකථනය නැවත පණගැන්වීමෙන් පසුවද සිහි කැඳවීම් ස්වයංක්‍රීයව සුරැකේ.",
        sectionPersonalization = "පෞද්ගලීකරණය සහ පෙනුම",
        sectionCalendar = "දින දර්ශන සැකසුම්",
        sectionDataPrivacy = "දත්ත, උපස්ථ සහ පෞද්ගලිකත්වය",
        sectionAbout = "දිනදසුන පිළිබඳව",
        settingLanguage = "භාෂාව",
        settingAppearance = "ආලෝක / අඳුරු මාදිලිය",
        settingMonthlyPhotos = "මාසික ශ්‍රී ලංකා ඡායාරූප තේමා",
        settingMonthlyPhotosDesc = "සෑම මාසයක් සඳහාම සුන්දර ශ්‍රී ලංකා දර්ශන පෙන්වන්න",
        settingAccentColor = "ප්‍රධාන වර්ණ තේමාව",
        settingFontSize = "අකුරු ප්‍රමාණය",
        settingFirstDayOfWeek = "සතියේ පළමු දිනය",
        settingTimeZone = "වේලා කලාපය",
        settingHolidayFilters = "දින දර්ශනයේ පෙන්වන නිවාඩු ප්‍රවර්ග",
        settingNotifications = "සිහි කැඳවීම් සැකසුම්",
        settingBackupExport = "දත්ත උපස්ථ කරන්න (JSON)",
        settingBackupImport = "උපස්ථයෙන් ප්‍රතිසාධනය කරන්න",
        settingHolidayUpdate = "නිල නිවාඩු දත්ත යාවත්කාලීන ආයාත කරන්න",
        settingPremiumTier = "දිනදසුන Free සහ Premium",
        settingPrivacyPolicy = "පෞද්ගලිකත්ව ප්‍රතිපත්තිය",
        settingPhotoCredits = "ඡායාරූප සහ අකුරු බලපත්‍ර",
        settingAbout = "දිනදසුන V1.0 සහ නිවාඩු මූලාශ්‍ර",
        backupExportSuccess = "සිදුවීම් සාර්ථකව උපස්ථ කරන ලදී",
        backupImportSuccess = { "සිදුවීම් $it ක් සාර්ථකව ප්‍රතිසාධනය කරන ලදී" },
        backupError = "ගොනුව කියවීමේ හෝ ලිවීමේ දෝෂයක් ඇති විය",
        holidayUpdateSuccess = { "නිවාඩු දත්ත අනුවාදය $it සාර්ථකව ආයාත විය" },
        holidayUpdateError = "වලංගු නොවන නිවාඩු දත්ත JSON ගොනුවකි",
        freeTierTitle = "නොමිලේ අනුවාදය (Free)",
        premiumTierTitle = "ප්‍රීමියම් අනුවාදය (Premium)",
        billingPreviewNotice = "Google Play Billing ව්‍යුහය සූදානම් කර ඇත. V1.0 හි සැබෑ ගෙවීම් හෝ වෙළඳ දැන්වීම් සක්‍රීය කර නොමැත.",
        freeFeatures = listOf(
            "ශ්‍රී ලංකා සම්පූර්ණ දින දර්ශනය (මාසික, සතිපතා, දෛනික, වාර්ෂික)",
            "නිල රජයේ, බැංකු, වෙළෙඳ සහ පෝය නිවාඩු දින",
            "සත්‍යාපිත චන්ද්‍ර කලා (SLST)",
            "මාසික ශ්‍රී ලංකා ඡායාරූප තේමා 12",
            "පෞද්ගලික සිදුවීම්, පුනරාවර්තන සහ මූලික සිහි කැඳවීම්",
            "මුල් තිරයේ විජට් (Home Screen Widgets)"
        ),
        premiumFeatures = listOf(
            "සුවිශේෂී ප්‍රීමියම් තේමා සහ වර්ණ පැලට්",
            "ඔබගේම ඡායාරූප මාසික තේමා ලෙස එක් කිරීම",
            "උසස් විජට් අභිරුචිකරණය",
            "බහු අභිරුචි සිහි කැඳවීම් විකල්ප",
            "සංකේතාත්මක උපස්ථ සහ ප්‍රතිසාධනය",
            "සම්පූර්ණයෙන්ම වෙළඳ දැන්වීම් රහිත අත්දැකීම"
        ),
        privacyPolicyBody = """
            දිනදසුන (Dinadasuna V1.0) ඔබගේ පෞද්ගලිකත්වයට ඉහළම ප්‍රමුඛතාවය ලබා දෙයි.

            1. දේශීය දත්ත ගබඩාව (Local-First):
            ඔබ ඇතුළත් කරන සියලුම සිදුවීම්, උපන්දින, සටහන් සහ සැකසුම් ඔබගේ දුරකථනයේ පමණක් (Room Database සහ DataStore) සුරැකේ. කිසිදු බාහිර සේවාදායකයකට යවනු නොලැබේ.

            2. ගිණුම් හෝ ලුහුබැඳීම් නොමැත:
            මෙම යෙදුම භාවිතා කිරීමට ලියාපදිංචි වීම අවශ්‍ය නොවේ. කිසිදු විශ්ලේෂණ, ලුහුබැඳීම් හෝ වෙළඳ දැන්වීම් SDK අඩංගු නොවේ.

            3. අවම අවසරයන්:
            • POST_NOTIFICATIONS — ඔබ කැමැත්තෙන් සක්‍රීය කරන පෝය, නිවාඩු සහ සිදුවීම් සිහි කැඳවීම් පෙන්වීමට පමණි.
            • RECEIVE_BOOT_COMPLETED — දුරකථනය නැවත පණගැන්වීමෙන් පසු සිහි කැඳවීම් යළි පිහිටුවීමට පමණි.

            4. අන්තර්ජාලය නොමැතිව ක්‍රියාත්මක වීම:
            සියලුම ඡායාරූප, නිවාඩු දත්ත සහ දින දර්ශන විශේෂාංග සම්පූර්ණයෙන්ම අන්තර්ජාලය නොමැතිව (Offline) ක්‍රියාත්මක වේ.
        """.trimIndent(),
        aboutDescription = "දිනදසුන යනු ශ්‍රී ලංකාවේ සංස්කෘතිය, සුන්දර දර්ශන සහ නිල නිවාඩු දත්ත එක්තැන් කළ නවීන ස්මාර්ට් දින දර්ශනයකි."
    )

    private val englishStrings = AppStrings(
        language = AppLanguage.ENGLISH,
        appName = "Dinadasuna",
        appSubtitle = "Sri Lankan Smart Calendar",
        navCalendar = "Calendar",
        navEvents = "Events",
        navHolidays = "Holidays",
        navReminders = "Reminders",
        navSettings = "Settings",
        today = "Today",
        addEvent = "Add Event",
        editEvent = "Edit Event",
        save = "Save",
        cancel = "Cancel",
        delete = "Delete",
        close = "Close",
        search = "Search",
        viewOnCalendar = "Open on Calendar",
        confirmDeleteTitle = "Delete this event?",
        confirmDeleteMessage = "This event will be permanently deleted and cannot be undone.",
        allDay = "All Day",
        startTime = "Start Time",
        endTime = "End Time",
        dateLabel = "Date",
        titleLabel = "Title",
        notesLabel = "Notes",
        categoryLabel = "Category",
        colorLabel = "Event Color",
        recurrenceLabel = "Repeat",
        customDaysInterval = "Interval (every N days)",
        reminderLabel = "Reminder",
        noReminder = "No reminder",
        atTime = "At event time",
        minutesBefore = { "$it minutes before" },
        oneHourBefore = "1 hour before",
        oneDayBefore = "1 day before",
        nextPoyaTitle = "Next Poya Day",
        nextHolidayTitle = "Next Public Holiday",
        todaysEventsTitle = "Today's Events",
        upcomingRemindersTitle = "Upcoming Reminders",
        selectedDateEventsTitle = "Selected Date Details",
        noEventsOnDate = "No personal events scheduled for this date.",
        noUpcomingEvents = "No upcoming personal events.",
        inDays = { if (it == 1L) "In 1 day" else "In $it days" },
        todayTag = "Today",
        tomorrowTag = "Tomorrow",
        unverifiedYearNotice = { "Official gazetted Sri Lankan holiday data for $it has not been published or imported yet." },
        jumpToMonthYear = "Select Month & Year",
        yearLabel = "Year",
        monthLabel = "Month",
        leapYearBadge = "Leap Year",
        tabAllHolidays = "All Holidays",
        tabPoyaLunar = "Poya & Lunar",
        tabUpcoming = "Upcoming",
        searchHolidaysHint = "Search Sri Lankan holidays...",
        verifiedDataBadge = "Officially Verified",
        officialSourcesTitle = "Official Data Sources",
        lastUpdatedLabel = "Last Updated",
        datasetVersionLabel = "Dataset Version",
        slstTimeLabel = "Sri Lanka Standard Time (SLST UTC+05:30)",
        poyaCalendarTitle = "Full Moon Poya Calendar",
        moonPhasesTitle = "Verified Moon Phases (SLST)",
        additionalPoyaTag = "Additional Official Poya",
        noHolidaysMatch = "No holidays match your current filter.",
        weekendBankNote = "All Saturdays and Sundays are official Bank Holidays in Sri Lanka.",
        searchEventsHint = "Search personal events...",
        allCategories = "All",
        eventTitleRequired = "Please enter an event title",
        eventSavedToast = "Event saved",
        eventDeletedToast = "Event deleted",
        remindersHeaderSubtitle = "Manage reliable local alerts for Poya days, public holidays, birthdays, and personal events.",
        notificationPermTitle = "Notification Permission Needed",
        notificationPermDesc = "Allow notifications so Dinadasuna can alert you for Poya days, holidays, and scheduled events.",
        grantPermission = "Allow",
        permissionGranted = "Notification permission granted",
        eventRemindersToggle = "Personal Event Reminders",
        birthdayRemindersToggle = "Birthday Reminders",
        anniversaryRemindersToggle = "Anniversary Reminders",
        poyaRemindersToggle = "Full Moon Poya Reminders",
        holidayRemindersToggle = "Public Holiday Reminders",
        defaultAlertTimeLabel = "Daily Poya & Holiday Alert Time",
        sendTestNotification = "Send Test Notification",
        testNotifSent = "Test notification delivered",
        scheduledUpcomingTitle = "Active Upcoming Reminders",
        rebootPreservedNote = "Scheduled reminders are automatically restored after device restart.",
        sectionPersonalization = "Personalization & Themes",
        sectionCalendar = "Calendar Engine",
        sectionDataPrivacy = "Data, Backup & Privacy",
        sectionAbout = "About Dinadasuna",
        settingLanguage = "Language",
        settingAppearance = "Light / Dark Mode",
        settingMonthlyPhotos = "Monthly Sri Lankan Photographs",
        settingMonthlyPhotosDesc = "Display curated Sri Lankan landscapes at the top of each month",
        settingAccentColor = "Accent Color Theme",
        settingFontSize = "Font Size",
        settingFirstDayOfWeek = "First Day of Week",
        settingTimeZone = "Time Zone",
        settingHolidayFilters = "Visible Holiday Categories",
        settingNotifications = "Notification Preferences",
        settingBackupExport = "Export Local Backup (JSON)",
        settingBackupImport = "Restore from Backup (JSON)",
        settingHolidayUpdate = "Import Versioned Holiday Update",
        settingPremiumTier = "Dinadasuna Free & Premium",
        settingPrivacyPolicy = "Privacy Policy",
        settingPhotoCredits = "Photography & Font Licenses",
        settingAbout = "About V1.0 & Official Sources",
        backupExportSuccess = "Events backed up locally",
        backupImportSuccess = { "Restored $it events from backup" },
        backupError = "Could not read or write the selected file",
        holidayUpdateSuccess = { "Imported holiday dataset version $it" },
        holidayUpdateError = "Invalid holiday dataset JSON format",
        freeTierTitle = "Free Version",
        premiumTierTitle = "Premium Version",
        billingPreviewNotice = "Google Play Billing architecture is integrated and ready. Real payments and advertisements are NOT active in V1.0.",
        freeFeatures = listOf(
            "Complete Sri Lankan Gregorian Calendar (Month, Week, Day, Annual)",
            "Verified Public, Bank, Mercantile & Full Moon Poya holidays",
            "Astronomically verified Moon Phases in SLST",
            "12 curated offline Sri Lankan monthly photographic themes",
            "Personal events, recurrences & local reminders",
            "5 Glance Home Screen Widgets"
        ),
        premiumFeatures = listOf(
            "Exclusive heritage premium themes & palettes",
            "Custom personal photographs for monthly banners",
            "Advanced widget layout customization",
            "Multi-stage custom reminder schedules",
            "Encrypted automated backup & restore",
            "Guaranteed ad-free experience"
        ),
        privacyPolicyBody = """
            Dinadasuna V1.0 is built as a local-first, privacy-respecting Sri Lankan calendar application.

            1. Local-First Data Storage:
            All personal events, birthdays, notes, and preferences are stored strictly on your device using Android Room Database and Jetpack DataStore. Nothing is uploaded to external servers.

            2. No Accounts or Tracking:
            No registration is required to use Dinadasuna. The app contains zero analytics trackers, zero advertising SDKs, and zero unauthorized photo uploads.

            3. Minimal Permissions:
            • POST_NOTIFICATIONS — Used solely to deliver reminders you opt into.
            • RECEIVE_BOOT_COMPLETED — Used solely to restore your scheduled reminders after a device restart.

            4. Full Offline Operation:
            All 12 monthly photographs, verified Sri Lankan holiday schedules, lunar phases, and personal productivity tools operate 100% offline.
        """.trimIndent(),
        aboutDescription = "Dinadasuna blends Sri Lankan heritage, curated photography, official holiday schedules, and modern productivity in a native Android experience."
    )

    private val tamilStrings = AppStrings(
        language = AppLanguage.TAMIL,
        appName = "தினதசுன",
        appSubtitle = "இலங்கை ஸ்மார்ட் நாட்காட்டி",
        navCalendar = "நாட்காட்டி",
        navEvents = "நிகழ்வுகள்",
        navHolidays = "விடுமுறைகள்",
        navReminders = "நினைவூட்டல்",
        navSettings = "அமைப்புகள்",
        today = "இன்று",
        addEvent = "நிகழ்வு சேர்",
        editEvent = "நிகழ்வு திருத்து",
        save = "சேமி",
        cancel = "ரத்து",
        delete = "நீக்கு",
        close = "மூடு",
        search = "தேடு",
        viewOnCalendar = "நாட்காட்டியில் காண்க",
        confirmDeleteTitle = "இந்த நிகழ்வை நீக்கவா?",
        confirmDeleteMessage = "இந்த நிகழ்வு நிரந்தரமாக நீக்கப்படும். இதை மீட்டெடுக்க முடியாது.",
        allDay = "நாள் முழுவதும்",
        startTime = "தொடக்க நேரம்",
        endTime = "முடிவு நேரம்",
        dateLabel = "திகதி",
        titleLabel = "தலைப்பு",
        notesLabel = "குறிப்புகள்",
        categoryLabel = "வகை",
        colorLabel = "நிறம்",
        recurrenceLabel = "மீண்டும் நிகழும்",
        customDaysInterval = "நாள் இடைவெளி (ஒவ்வொரு N நாட்களும்)",
        reminderLabel = "நினைவூட்டல்",
        noReminder = "நினைவூட்டல் இல்லை",
        atTime = "நிகழ்வு நேரத்தில்",
        minutesBefore = { "$it நிமிடங்களுக்கு முன்" },
        oneHourBefore = "1 மணி நேரத்திற்கு முன்",
        oneDayBefore = "1 நாளுக்கு முன்",
        nextPoyaTitle = "அடுத்த பௌர்ணமி தினம்",
        nextHolidayTitle = "அடுத்த அரச விடுமுறை",
        todaysEventsTitle = "இன்றைய நிகழ்வுகள்",
        upcomingRemindersTitle = "வரவிருக்கும் நினைவூட்டல்கள்",
        selectedDateEventsTitle = "தேர்ந்தெடுக்கப்பட்ட திகதி விபரம்",
        noEventsOnDate = "இந்த திகதியில் தனிப்பட்ட நிகழ்வுகள் இல்லை.",
        noUpcomingEvents = "வரவிருக்கும் நிகழ்வுகள் இல்லை.",
        inDays = { "$it நாட்களில்" },
        todayTag = "இன்று",
        tomorrowTag = "நாளை",
        unverifiedYearNotice = { "$it ஆம் ஆண்டிற்கான உத்தியோகபூர்வ இலங்கை விடுமுறைத் தரவு இன்னும் வெளியிடப்படவில்லை." },
        jumpToMonthYear = "மாதம் மற்றும் ஆண்டைத் தேர்ந்தெடுக்கவும்",
        yearLabel = "ஆண்டு",
        monthLabel = "மாதம்",
        leapYearBadge = "லீப் ஆண்டு",
        tabAllHolidays = "அனைத்து விடுமுறை",
        tabPoyaLunar = "பௌர்ணமி & சந்திரன்",
        tabUpcoming = "வரவிருக்கும்",
        searchHolidaysHint = "விடுமுறைகளைத் தேடுங்கள்...",
        verifiedDataBadge = "உத்தியோகபூர்வ சரிபார்ப்பு",
        officialSourcesTitle = "உத்தியோகபூர்வ தரவு மூலங்கள்",
        lastUpdatedLabel = "கடைசி புதுப்பிப்பு",
        datasetVersionLabel = "தரவு பதிப்பு",
        slstTimeLabel = "இலங்கை நியம நேரம் (SLST UTC+05:30)",
        poyaCalendarTitle = "முழு நோன்மதி பௌர்ணமி நாட்காட்டி",
        moonPhasesTitle = "சரிபார்க்கப்பட்ட சந்திர நிலைகள் (SLST)",
        additionalPoyaTag = "மேலதிக பௌர்ணமி",
        noHolidaysMatch = "தேர்ந்தெடுக்கப்பட்ட வடிகட்டிக்கு விடுமுறைகள் இல்லை.",
        weekendBankNote = "அனைத்து சனி மற்றும் ஞாயிறு தினங்கள் வங்கி விடுமுறைகளாகும்.",
        searchEventsHint = "நிகழ்வுகளைத் தேடுங்கள்...",
        allCategories = "அனைத்தும்",
        eventTitleRequired = "தயவுசெய்து தலைப்பை உள்ளிடவும்",
        eventSavedToast = "நிகழ்வு சேமிக்கப்பட்டது",
        eventDeletedToast = "நிகழ்வு நீக்கப்பட்டது",
        remindersHeaderSubtitle = "பௌர்ணமி, அரச விடுமுறைகள் மற்றும் தனிப்பட்ட நிகழ்வுகளுக்கான நினைவூட்டல்களை நிர்வகிக்கவும்.",
        notificationPermTitle = "அறிவிப்பு அனுமதி தேவை",
        notificationPermDesc = "பௌர்ணமி மற்றும் நிகழ்வு நினைவூட்டல்களைப் பெற அறிவிப்பு அனுமதியை வழங்கவும்.",
        grantPermission = "அனுமதி வழங்கு",
        permissionGranted = "அறிவிப்பு அனுமதி வழங்கப்பட்டது",
        eventRemindersToggle = "தனிப்பட்ட நிகழ்வு நினைவூட்டல்",
        birthdayRemindersToggle = "பிறந்தநாள் நினைவூட்டல்",
        anniversaryRemindersToggle = "ஆண்டுவிழா நினைவூட்டல்",
        poyaRemindersToggle = "பௌர்ணமி தின நினைவூட்டல்",
        holidayRemindersToggle = "அரச விடுமுறை நினைவூட்டல்",
        defaultAlertTimeLabel = "பௌர்ணமி & விடுமுறை அறிவிப்பு நேரம்",
        sendTestNotification = "சோதனை அறிவிப்பை அனுப்புக",
        testNotifSent = "சோதனை அறிவிப்பு அனுப்பப்பட்டது",
        scheduledUpcomingTitle = "செயலில் உள்ள வரவிருக்கும் நினைவூட்டல்கள்",
        rebootPreservedNote = "சாதனம் மறுதொடக்கம் செய்யப்பட்ட பிறகும் நினைவூட்டல்கள் பாதுகாக்கப்படும்.",
        sectionPersonalization = "தனிப்பயனாக்கம் & தோற்றம்",
        sectionCalendar = "நாட்காட்டி அமைப்புகள்",
        sectionDataPrivacy = "தரவு, காப்பு & தனியுரிமை",
        sectionAbout = "தினதசுன பற்றி",
        settingLanguage = "மொழி",
        settingAppearance = "ஒளி / இருண்ட பயன்முறை",
        settingMonthlyPhotos = "மாதாந்த இலங்கை புகைப்படங்கள்",
        settingMonthlyPhotosDesc = "ஒவ்வொரு மாதமும் இலங்கையின் அழகிய காட்சிகளைக் காண்பி",
        settingAccentColor = "முதன்மை நிற தீம்",
        settingFontSize = "எழுத்துரு அளவு",
        settingFirstDayOfWeek = "வாரத்தின் முதல் நாள்",
        settingTimeZone = "நேர மண்டலம்",
        settingHolidayFilters = "விடுமுறை வகை வடிகட்டிகள்",
        settingNotifications = "அறிவிப்பு விருப்பங்கள்",
        settingBackupExport = "உள்ளூர் காப்புப்பிரதி (JSON)",
        settingBackupImport = "காப்புப்பிரதியிலிருந்து மீட்டமை",
        settingHolidayUpdate = "விடுமுறை தரவு புதுப்பிப்பை இறக்குமதி செய்",
        settingPremiumTier = "தினதசுன Free & Premium",
        settingPrivacyPolicy = "தனியுரிமைக் கொள்கை",
        settingPhotoCredits = "புகைப்படம் & எழுத்துரு உரிமங்கள்",
        settingAbout = "பதிப்பு 1.0 & அதிகாரப்பூர்வ மூலங்கள்",
        backupExportSuccess = "நிகழ்வுகள் உள்ளூரில் சேமிக்கப்பட்டன",
        backupImportSuccess = { "$it நிகழ்வுகள் வெற்றிகரமாக மீட்டமைக்கப்பட்டன" },
        backupError = "கோப்பை வாசிக்க அல்லது எழுத முடியவில்லை",
        holidayUpdateSuccess = { "விடுமுறை தரவு பதிப்பு $it இறக்குமதி செய்யப்பட்டது" },
        holidayUpdateError = "செல்லுபடியாகாத JSON கோப்பு",
        freeTierTitle = "இலவச பதிப்பு (Free)",
        premiumTierTitle = "பிரீமியம் பதிப்பு (Premium)",
        billingPreviewNotice = "Google Play Billing கட்டமைப்பு தயாராக உள்ளது. V1.0 பதிப்பில் உண்மையான கட்டணங்கள் அல்லது விளம்பரங்கள் இயக்கப்படவில்லை.",
        freeFeatures = listOf(
            "முழுமையான இலங்கை நாட்காட்டி (மாதம், வாரம், நாள், ஆண்டு)",
            "சரிபார்க்கப்பட்ட அரச, வங்கி, வர்த்தக & பௌர்ணமி விடுமுறைகள்",
            "இலங்கை நியம நேர சந்திர நிலைகள் (SLST)",
            "12 இலங்கை மாதாந்த புகைப்படத் தீம்கள்",
            "தனிப்பட்ட நிகழ்வுகள் மற்றும் நினைவூட்டல்கள்",
            "முகப்புத் திரை விட்ஜெட்டுகள்"
        ),
        premiumFeatures = listOf(
            "பிரத்யேக பிரீமியம் தீம்கள்",
            "தனிப்பயன் மாதாந்த புகைப்படங்கள்",
            "மேம்பட்ட விட்ஜெட் தனிப்பயனாக்கம்",
            "கூடுதல் நினைவூட்டல் விருப்பங்கள்",
            "மறைகுறியாக்கப்பட்ட காப்பு & மீட்டமைப்பு",
            "விளம்பரமில்லாத அனுபவம்"
        ),
        privacyPolicyBody = """
            தினதசுன V1.0 உங்கள் தனியுரிமைக்கு முழு முன்னுரிமை அளிக்கிறது.

            1. உள்ளூர் தரவு சேமிப்பு:
            உங்கள் நிகழ்வுகள், பிறந்தநாள்கள் மற்றும் அமைப்புகள் உங்கள் சாதனத்தில் மட்டுமே (Room & DataStore) சேமிக்கப்படுகின்றன.

            2. கணக்கு அல்லது கண்காணிப்பு இல்லை:
            பதிவு செய்யத் தேவையில்லை. விளம்பரங்கள் அல்லது கண்காணிப்பு கருவிகள் எதுவும் இல்லை.

            3. குறைந்தபட்ச அனுமதிகள்:
            அறிவிப்புகள் (POST_NOTIFICATIONS) மற்றும் மறுதொடக்கத்திற்குப் பின் நினைவூட்டல்களை மீட்டெடுத்தல் (RECEIVE_BOOT_COMPLETED) மட்டுமே பயன்படுத்தப்படுகின்றன.
        """.trimIndent(),
        aboutDescription = "தினதசுன என்பது இலங்கையின் கலாச்சாரம், இயற்கை அழகு மற்றும் அதிகாரப்பூர்வ விடுமுறைத் தரவுகளை இணைக்கும் நவீன ஸ்மார்ட் நாட்காட்டி."
    )
}

val LocalStrings = staticCompositionLocalOf { LocalizationProvider.getStrings(AppLanguage.SINHALA) }
