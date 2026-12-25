package lk.dinadasuna.calendar.domain

import lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime

data class CalendarDayCell(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isWeekend: Boolean
)

/**
 * Pure Gregorian calendar engine anchored to Sri Lanka Standard Time (Asia/Colombo, UTC+05:30).
 * Never hardcodes grids; uses java.time APIs for leap years and exact day-of-week layouts.
 */
object CalendarEngine {
    val SRI_LANKA_ZONE: ZoneId = ZoneId.of("Asia/Colombo")

    fun todayInSriLanka(): LocalDate = LocalDate.now(SRI_LANKA_ZONE)

    fun nowInSriLanka(): ZonedDateTime = ZonedDateTime.now(SRI_LANKA_ZONE)

    fun isLeapYear(year: Int): Boolean = Year.isLeap(year.toLong())

    fun daysInMonth(year: Int, month: Int): Int = YearMonth.of(year, month).lengthOfMonth()

    /**
     * Computes the traditional Sri Lankan Buddhist Era (බුද්ධ වර්ෂ / BE) year.
     * In Sri Lanka, the Buddhist Era increments on Vesak Full Moon Poya Day
     * (year + 543 prior to Vesak Poya; year + 544 on and after Vesak Poya).
     */
    fun buddhistEraYear(date: LocalDate, vesakPoyaDate: LocalDate? = null): Int {
        val vesak = vesakPoyaDate ?: LocalDate.of(date.year, 5, 15)
        return if (!date.isBefore(vesak)) date.year + 544 else date.year + 543
    }

    fun orderedDaysOfWeek(firstDayOfWeek: FirstDayOfWeekOption): List<DayOfWeek> =
        when (firstDayOfWeek) {
            FirstDayOfWeekOption.SUNDAY -> listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
            )
            FirstDayOfWeekOption.MONDAY -> listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY
            )
        }

    /**
     * Generates a complete 42-day (6-row x 7-col) monthly grid so layout height remains rock-solid
     * during smooth horizontal swiping between months.
     */
    fun buildMonthGrid(
        yearMonth: YearMonth,
        firstDayOfWeek: FirstDayOfWeekOption,
        today: LocalDate = todayInSriLanka()
    ): List<CalendarDayCell> {
        val firstOfMonth = yearMonth.atDay(1)
        val firstDow = if (firstDayOfWeek == FirstDayOfWeekOption.SUNDAY) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
        val leadingEmptyDays = (firstOfMonth.dayOfWeek.value - firstDow.value + 7) % 7
        val gridStart = firstOfMonth.minusDays(leadingEmptyDays.toLong())

        return List(42) { index ->
            val date = gridStart.plusDays(index.toLong())
            CalendarDayCell(
                date = date,
                isCurrentMonth = date.year == yearMonth.year && date.month == yearMonth.month,
                isToday = date == today,
                isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
            )
        }
    }

    /**
     * Returns the 7 days of the week containing [referenceDate].
     */
    fun buildWeekDays(
        referenceDate: LocalDate,
        firstDayOfWeek: FirstDayOfWeekOption
    ): List<LocalDate> {
        val firstDow = if (firstDayOfWeek == FirstDayOfWeekOption.SUNDAY) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
        val offset = (referenceDate.dayOfWeek.value - firstDow.value + 7) % 7
        val startOfWeek = referenceDate.minusDays(offset.toLong())
        return List(7) { idx -> startOfWeek.plusDays(idx.toLong()) }
    }

    /**
     * Builds all 12 months for annual calendar view.
     */
    fun buildYearMonths(year: Int): List<YearMonth> =
        (1..12).map { month -> YearMonth.of(year, month) }
}
