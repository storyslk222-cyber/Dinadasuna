package lk.dinadasuna.calendar.data.model

import java.time.LocalDate

data class SriLankanHoliday(
    val id: String,
    val date: LocalDate,
    val nameSi: String,
    val nameEn: String,
    val nameTa: String,
    val descriptionSi: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val classifications: Set<HolidayClassification>,
    val poyaKey: String? = null,
    val isAdditionalPoya: Boolean = false
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> nameSi
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa
    }

    fun localizedDescription(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> descriptionSi
        AppLanguage.ENGLISH -> descriptionEn
        AppLanguage.TAMIL -> descriptionTa
    }

    val isPoya: Boolean get() = HolidayClassification.POYA in classifications
    val isPublic: Boolean get() = HolidayClassification.PUBLIC in classifications
    val isBank: Boolean get() = HolidayClassification.BANK in classifications
    val isMercantile: Boolean get() = HolidayClassification.MERCANTILE in classifications
}

data class HolidayDatasetMetadata(
    val schemaVersion: Int,
    val datasetVersion: String,
    val lastUpdated: String,
    val verifiedYears: Set<Int>,
    val sources: List<HolidaySourceInfo>,
    val notesSi: String,
    val notesEn: String,
    val notesTa: String
) {
    fun localizedNotes(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> notesSi
        AppLanguage.ENGLISH -> notesEn
        AppLanguage.TAMIL -> notesTa
    }
}

data class MoonPhaseEvent(
    val date: LocalDate,
    val timeSlst: String,
    val phase: MoonPhaseType,
    val note: String? = null
)

data class LunarDatasetMetadata(
    val timeZone: String,
    val utcOffset: String,
    val verifiedYears: Set<Int>,
    val sources: List<String>
)
