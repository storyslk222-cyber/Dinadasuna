package lk.dinadasuna.calendar.data.repository

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.HolidayDatasetJson
import lk.dinadasuna.calendar.data.model.HolidayDatasetMetadata
import lk.dinadasuna.calendar.data.model.SriLankanHoliday
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

/**
 * Loads the verified offline Sri Lankan holiday dataset bundled in assets and supports
 * versioned official holiday-data updates stored locally (schema-validated JSON).
 * Never guesses or fabricates holidays for unverified years.
 */
class HolidayRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val overrideFile: File
        get() = File(context.filesDir, "sri_lanka_holidays_override.json")

    private val _holidays = MutableStateFlow<List<SriLankanHoliday>>(emptyList())
    val holidays: StateFlow<List<SriLankanHoliday>> = _holidays.asStateFlow()

    private val _metadata = MutableStateFlow<HolidayDatasetMetadata?>(null)
    val metadata: StateFlow<HolidayDatasetMetadata?> = _metadata.asStateFlow()

    init {
        loadBestAvailableDataset()
    }

    fun loadBestAvailableDataset() {
        val rawJson = if (overrideFile.exists()) {
            runCatching { overrideFile.readText() }.getOrNull()
        } else null

        val bundledJson = context.assets.open("data/sri_lanka_holidays.json")
            .bufferedReader().use { it.readText() }

        val parsedBundled = parseHolidayDataset(bundledJson)
        val parsedOverride = rawJson?.let { runCatching { parseHolidayDataset(it) }.getOrNull() }

        val active = if (parsedOverride != null &&
            parsedOverride.first.schemaVersion == parsedBundled.first.schemaVersion &&
            parsedOverride.first.datasetVersion >= parsedBundled.first.datasetVersion
        ) {
            parsedOverride
        } else {
            parsedBundled
        }

        _metadata.value = active.first
        _holidays.value = active.second
    }

    /**
     * Validates and applies a versioned official holiday JSON update bundle for future years
     * or gazette amendments.
     */
    fun importVersionedHolidayUpdate(jsonContent: String): Result<HolidayDatasetMetadata> = runCatching {
        val (meta, list) = parseHolidayDataset(jsonContent)
        require(meta.schemaVersion == 1) { "Unsupported holiday dataset schema version: ${meta.schemaVersion}" }
        require(list.isNotEmpty()) { "Holiday dataset contains no verified entries" }
        require(meta.verifiedYears.isNotEmpty()) { "Dataset must declare verifiedYears" }
        overrideFile.writeText(jsonContent)
        _metadata.value = meta
        _holidays.value = list
        meta
    }

    fun resetToBundledDataset() {
        if (overrideFile.exists()) overrideFile.delete()
        loadBestAvailableDataset()
    }

    fun holidaysForDate(
        date: LocalDate,
        allowedCategories: Set<HolidayClassification> = HolidayClassification.entries.toSet()
    ): List<SriLankanHoliday> = _holidays.value.filter { holiday ->
        holiday.date == date && holiday.classifications.any { it in allowedCategories }
    }

    fun holidaysForMonth(
        yearMonth: YearMonth,
        allowedCategories: Set<HolidayClassification> = HolidayClassification.entries.toSet()
    ): List<SriLankanHoliday> = _holidays.value.filter { holiday ->
        holiday.date.year == yearMonth.year &&
            holiday.date.month == yearMonth.month &&
            holiday.classifications.any { it in allowedCategories }
    }

    fun holidaysForYear(year: Int): List<SriLankanHoliday> =
        _holidays.value.filter { it.date.year == year }

    fun isYearVerified(year: Int): Boolean =
        _metadata.value?.verifiedYears?.contains(year) == true

    fun poyaDaysForYear(year: Int): List<SriLankanHoliday> =
        _holidays.value.filter { it.date.year == year && it.isPoya }

    fun nextPoyaOnOrAfter(date: LocalDate): SriLankanHoliday? =
        _holidays.value.firstOrNull { !it.date.isBefore(date) && it.isPoya }

    fun nextPublicHolidayOnOrAfter(date: LocalDate): SriLankanHoliday? =
        _holidays.value.firstOrNull { !it.date.isBefore(date) && it.isPublic }

    fun upcomingHolidays(fromDate: LocalDate, limit: Int = 10): List<SriLankanHoliday> =
        _holidays.value.filter { !it.date.isBefore(fromDate) }.take(limit)

    companion object {
        fun parseHolidayDataset(rawJson: String): Pair<HolidayDatasetMetadata, List<SriLankanHoliday>> {
            val parser = Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
            val dto = parser.decodeFromString<HolidayDatasetJson>(rawJson)
            val meta = HolidayDatasetMetadata(
                schemaVersion = dto.schemaVersion,
                datasetVersion = dto.datasetVersion,
                lastUpdated = dto.lastUpdated,
                verifiedYears = dto.verifiedYears.toSet(),
                sources = dto.sources,
                notesSi = dto.notesSi,
                notesEn = dto.notesEn,
                notesTa = dto.notesTa
            )
            val holidays = dto.holidays.map { entry ->
                SriLankanHoliday(
                    id = entry.id,
                    date = LocalDate.parse(entry.date),
                    nameSi = entry.nameSi,
                    nameEn = entry.nameEn,
                    nameTa = entry.nameTa,
                    descriptionSi = entry.descriptionSi,
                    descriptionEn = entry.descriptionEn,
                    descriptionTa = entry.descriptionTa,
                    classifications = entry.classifications.toSet(),
                    poyaKey = entry.poyaKey,
                    isAdditionalPoya = entry.isAdditionalPoya
                )
            }.sortedBy { it.date }
            return meta to holidays
        }
    }
}
