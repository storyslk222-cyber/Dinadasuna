package lk.dinadasuna.calendar.data.model

import kotlinx.serialization.Serializable

enum class AppLanguage(val code: String, val nativeName: String) {
    SINHALA("si", "සිංහල"),
    ENGLISH("en", "English"),
    TAMIL("ta", "தமிழ்");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SINHALA
    }
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AccentPreset(val lightHex: Long, val darkHex: Long) {
    DYNAMIC_MONTHLY(0xFF0B6B4F, 0xFF52C99E),
    CEYLON_EMERALD(0xFF0B6B4F, 0xFF4DC69A),
    KANDYAN_GOLD(0xFFB5801E, 0xFFEAC066),
    OCEAN_SAPPHIRE(0xFF145DA0, 0xFF6FB3F2),
    LOTUS_CRIMSON(0xFFA62C3C, 0xFFF28B9A)
}

enum class FontScaleOption(val scale: Float) {
    SMALL(0.90f),
    NORMAL(1.00f),
    LARGE(1.14f),
    EXTRA_LARGE(1.28f)
}

enum class FirstDayOfWeekOption {
    SUNDAY, MONDAY
}

enum class CalendarViewMode {
    MONTHLY, WEEKLY, DAILY, ANNUAL
}

@Serializable
enum class HolidayClassification {
    PUBLIC,
    BANK,
    MERCANTILE,
    POYA,
    HINDU,
    MUSLIM,
    CHRISTIAN,
    NATIONAL
}

@Serializable
data class HolidaySourceInfo(
    val name: String,
    val url: String
)

@Serializable
data class HolidayJsonEntry(
    val id: String,
    val date: String,
    val nameSi: String,
    val nameEn: String,
    val nameTa: String,
    val descriptionSi: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val classifications: List<HolidayClassification>,
    val poyaKey: String? = null,
    val isAdditionalPoya: Boolean = false
)

@Serializable
data class HolidayDatasetJson(
    val schemaVersion: Int = 1,
    val datasetVersion: String,
    val lastUpdated: String,
    val verifiedYears: List<Int>,
    val sources: List<HolidaySourceInfo>,
    val notesSi: String,
    val notesEn: String,
    val notesTa: String,
    val holidays: List<HolidayJsonEntry>
)

@Serializable
enum class MoonPhaseType {
    NEW_MOON,
    FIRST_QUARTER,
    FULL_MOON,
    LAST_QUARTER
}

@Serializable
data class MoonPhaseJsonEntry(
    val date: String,
    val timeSlst: String,
    val phase: MoonPhaseType,
    val note: String? = null
)

@Serializable
data class LunarDatasetJson(
    val schemaVersion: Int = 1,
    val timeZone: String,
    val utcOffset: String,
    val verifiedYears: List<Int>,
    val sources: List<String>,
    val phases: List<MoonPhaseJsonEntry>
)
