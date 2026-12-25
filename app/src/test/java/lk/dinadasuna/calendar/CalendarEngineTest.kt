package lk.dinadasuna.calendar

import lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption
import lk.dinadasuna.calendar.domain.CalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarEngineTest {

    @Test
    fun leapYearCalculationsAreExact() {
        assertTrue(CalendarEngine.isLeapYear(2000))
        assertTrue(CalendarEngine.isLeapYear(2024))
        assertTrue(CalendarEngine.isLeapYear(2028))
        assertFalse(CalendarEngine.isLeapYear(1900))
        assertFalse(CalendarEngine.isLeapYear(2026))
        assertFalse(CalendarEngine.isLeapYear(2027))
        assertFalse(CalendarEngine.isLeapYear(2100))

        assertEquals(29, CalendarEngine.daysInMonth(2028, 2))
        assertEquals(28, CalendarEngine.daysInMonth(2027, 2))
    }

    @Test
    fun monthGridAlwaysContains42CellsWithCorrectFirstDay() {
        val jan2027 = YearMonth.of(2027, 1) // Jan 1, 2027 is Friday
        val gridSun = CalendarEngine.buildMonthGrid(jan2027, FirstDayOfWeekOption.SUNDAY, LocalDate.of(2027, 1, 15))
        assertEquals(42, gridSun.size)
        assertEquals(DayOfWeek.SUNDAY, gridSun.first().date.dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 27), gridSun.first().date)
        assertEquals(1, gridSun.count { it.isToday })
        assertEquals(31, gridSun.count { it.isCurrentMonth })

        val gridMon = CalendarEngine.buildMonthGrid(jan2027, FirstDayOfWeekOption.MONDAY, LocalDate.of(2027, 1, 15))
        assertEquals(42, gridMon.size)
        assertEquals(DayOfWeek.MONDAY, gridMon.first().date.dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 28), gridMon.first().date)
    }

    @Test
    fun weekBuilderContains7ConsecutiveDays() {
        val ref = LocalDate.of(2027, 4, 14) // Wednesday (Avurudu)
        val weekSun = CalendarEngine.buildWeekDays(ref, FirstDayOfWeekOption.SUNDAY)
        assertEquals(7, weekSun.size)
        assertEquals(LocalDate.of(2027, 4, 11), weekSun.first())
        assertEquals(LocalDate.of(2027, 4, 17), weekSun.last())

        val weekMon = CalendarEngine.buildWeekDays(ref, FirstDayOfWeekOption.MONDAY)
        assertEquals(LocalDate.of(2027, 4, 12), weekMon.first())
        assertEquals(LocalDate.of(2027, 4, 18), weekMon.last())
    }

    @Test
    fun annualOverviewHasAll12MonthsAndSriLankaTimeZone() {
        val months = CalendarEngine.buildYearMonths(2027)
        assertEquals(12, months.size)
        assertEquals(YearMonth.of(2027, 1), months.first())
        assertEquals(YearMonth.of(2027, 12), months.last())
        assertEquals("Asia/Colombo", CalendarEngine.SRI_LANKA_ZONE.id)
    }

    @Test
    fun buddhistEraIncrementsOnVesakPoya() {
        val vesak2027 = LocalDate.of(2027, 5, 19)
        assertEquals(2570, CalendarEngine.buddhistEraYear(LocalDate.of(2027, 5, 18), vesak2027))
        assertEquals(2571, CalendarEngine.buddhistEraYear(LocalDate.of(2027, 5, 19), vesak2027))
        assertEquals(2571, CalendarEngine.buddhistEraYear(LocalDate.of(2027, 12, 25), vesak2027))
    }
}
