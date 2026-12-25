package lk.dinadasuna.calendar.domain

import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.EventOccurrence
import lk.dinadasuna.calendar.data.model.RecurrenceType
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Expands personal events (including daily, weekly, monthly, yearly, and custom-interval
 * recurrences) across any requested date window with exact leap-year & month-end handling.
 */
object RecurrenceEngine {

    fun expandEventsInRange(
        events: List<CalendarEventEntity>,
        rangeStart: LocalDate,
        rangeEnd: LocalDate
    ): List<EventOccurrence> {
        if (rangeEnd.isBefore(rangeStart)) return emptyList()
        val result = mutableListOf<EventOccurrence>()
        for (event in events) {
            result.addAll(expandSingleEvent(event, rangeStart, rangeEnd))
        }
        return result.sortedWith(
            compareBy<EventOccurrence> { it.occurrenceDate }
                .thenBy { if (it.event.isAllDay) -1 else it.event.startTimeMinutes }
                .thenBy { it.event.title }
        )
    }

    fun expandSingleEvent(
        event: CalendarEventEntity,
        rangeStart: LocalDate,
        rangeEnd: LocalDate
    ): List<EventOccurrence> {
        val origin = event.startDate
        val effectiveEnd = event.recurrenceEndDate?.let { minDate(it, rangeEnd) } ?: rangeEnd
        if (origin.isAfter(effectiveEnd)) return emptyList()

        val interval = event.recurrenceInterval.coerceAtLeast(1)

        return when (event.recurrenceType) {
            RecurrenceType.NONE -> {
                if (!origin.isBefore(rangeStart) && !origin.isAfter(effectiveEnd)) {
                    listOf(EventOccurrence(event, origin))
                } else emptyList()
            }

            RecurrenceType.DAILY, RecurrenceType.CUSTOM_DAYS -> {
                val step = if (event.recurrenceType == RecurrenceType.DAILY) 1L else interval.toLong()
                val out = mutableListOf<EventOccurrence>()
                var current = if (origin.isBefore(rangeStart)) {
                    val daysDiff = ChronoUnit.DAYS.between(origin, rangeStart)
                    val jumps = (daysDiff + step - 1) / step
                    origin.plusDays(jumps * step)
                } else {
                    origin
                }
                while (!current.isAfter(effectiveEnd)) {
                    out.add(EventOccurrence(event, current))
                    current = current.plusDays(step)
                }
                out
            }

            RecurrenceType.WEEKLY -> {
                val stepDays = 7L * interval.toLong()
                val out = mutableListOf<EventOccurrence>()
                var current = if (origin.isBefore(rangeStart)) {
                    val daysDiff = ChronoUnit.DAYS.between(origin, rangeStart)
                    val jumps = (daysDiff + stepDays - 1) / stepDays
                    origin.plusDays(jumps * stepDays)
                } else {
                    origin
                }
                while (!current.isAfter(effectiveEnd)) {
                    out.add(EventOccurrence(event, current))
                    current = current.plusDays(stepDays)
                }
                out
            }

            RecurrenceType.MONTHLY -> {
                val out = mutableListOf<EventOccurrence>()
                var monthIndex = 0L
                if (origin.isBefore(rangeStart)) {
                    val monthsBetween = ChronoUnit.MONTHS.between(
                        YearMonth.from(origin),
                        YearMonth.from(rangeStart)
                    )
                    monthIndex = (monthsBetween / interval) * interval
                }
                while (true) {
                    val ym = YearMonth.from(origin).plusMonths(monthIndex)
                    val clampedDay = origin.dayOfMonth.coerceAtMost(ym.lengthOfMonth())
                    val candidate = ym.atDay(clampedDay)
                    if (candidate.isAfter(effectiveEnd)) break
                    if (!candidate.isBefore(rangeStart) && !candidate.isBefore(origin)) {
                        out.add(EventOccurrence(event, candidate))
                    }
                    monthIndex += interval
                }
                out
            }

            RecurrenceType.YEARLY -> {
                val out = mutableListOf<EventOccurrence>()
                var yearOffset = 0
                if (origin.year < rangeStart.year) {
                    yearOffset = ((rangeStart.year - origin.year) / interval) * interval
                }
                while (true) {
                    val targetYear = origin.year + yearOffset
                    val ym = YearMonth.of(targetYear, origin.month)
                    val clampedDay = origin.dayOfMonth.coerceAtMost(ym.lengthOfMonth())
                    val candidate = ym.atDay(clampedDay)
                    if (candidate.isAfter(effectiveEnd)) break
                    if (!candidate.isBefore(rangeStart) && !candidate.isBefore(origin)) {
                        out.add(EventOccurrence(event, candidate))
                    }
                    yearOffset += interval
                }
                out
            }
        }
    }

    fun nextOccurrenceOnOrAfter(
        event: CalendarEventEntity,
        fromDate: LocalDate,
        horizonYears: Long = 5L
    ): EventOccurrence? {
        val end = fromDate.plusYears(horizonYears)
        return expandSingleEvent(event, fromDate, end).firstOrNull()
    }

    private fun minDate(a: LocalDate, b: LocalDate): LocalDate = if (a.isBefore(b)) a else b
}
