package lk.dinadasuna.calendar.data.repository

import android.content.Context
import kotlinx.serialization.json.Json
import lk.dinadasuna.calendar.data.model.LunarDatasetJson
import lk.dinadasuna.calendar.data.model.LunarDatasetMetadata
import lk.dinadasuna.calendar.data.model.MoonPhaseEvent
import java.time.LocalDate
import java.time.YearMonth

/**
 * Provides astronomically verified Moon Phases (Full Moon, New Moon, First Quarter, Last Quarter)
 * in Sri Lanka Standard Time (Asia/Colombo, UTC+05:30). Never fabricates lunar data for unverified years.
 */
class LunarRepository(context: Context) {

    val metadata: LunarDatasetMetadata
    val phases: List<MoonPhaseEvent>

    init {
        val raw = context.assets.open("data/sri_lanka_lunar_phases.json")
            .bufferedReader().use { it.readText() }
        val (meta, list) = parseLunarDataset(raw)
        metadata = meta
        phases = list
    }

    fun phasesForDate(date: LocalDate): List<MoonPhaseEvent> =
        phases.filter { it.date == date }

    fun phasesForMonth(yearMonth: YearMonth): List<MoonPhaseEvent> =
        phases.filter { it.date.year == yearMonth.year && it.date.month == yearMonth.month }

    fun phasesForYear(year: Int): List<MoonPhaseEvent> =
        phases.filter { it.date.year == year }

    fun upcomingPhases(fromDate: LocalDate, limit: Int = 8): List<MoonPhaseEvent> =
        phases.filter { !it.date.isBefore(fromDate) }.take(limit)

    fun isYearVerified(year: Int): Boolean = year in metadata.verifiedYears

    companion object {
        fun parseLunarDataset(rawJson: String): Pair<LunarDatasetMetadata, List<MoonPhaseEvent>> {
            val parser = Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
            val dto = parser.decodeFromString<LunarDatasetJson>(rawJson)
            val meta = LunarDatasetMetadata(
                timeZone = dto.timeZone,
                utcOffset = dto.utcOffset,
                verifiedYears = dto.verifiedYears.toSet(),
                sources = dto.sources
            )
            val list = dto.phases.map {
                MoonPhaseEvent(
                    date = LocalDate.parse(it.date),
                    timeSlst = it.timeSlst,
                    phase = it.phase,
                    note = it.note
                )
            }.sortedBy { it.date }
            return meta to list
        }
    }
}
