package lk.dinadasuna.calendar

import lk.dinadasuna.calendar.data.local.BackupRestoreManager
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.EventCategory
import lk.dinadasuna.calendar.data.model.RecurrenceType
import lk.dinadasuna.calendar.domain.RecurrenceEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RecurrenceEngineTest {

    @Test
    fun dailyWeeklyAndCustomRecurrenceExpandAccurately() {
        val daily = CalendarEventEntity(
            id = 1,
            title = "Morning Meditation",
            startDateEpochDay = LocalDate.of(2027, 1, 1).toEpochDay(),
            recurrenceType = RecurrenceType.DAILY
        )
        val dailyOccs = RecurrenceEngine.expandSingleEvent(
            daily,
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 1, 5)
        )
        assertEquals(5, dailyOccs.size)

        val weekly = CalendarEventEntity(
            id = 2,
            title = "Dhamma School",
            startDateEpochDay = LocalDate.of(2027, 1, 3).toEpochDay(),
            recurrenceType = RecurrenceType.WEEKLY
        )
        val weeklyOccs = RecurrenceEngine.expandSingleEvent(
            weekly,
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 1, 31)
        )
        assertEquals(5, weeklyOccs.size)

        val custom = CalendarEventEntity(
            id = 3,
            title = "Every 3 Days Watering",
            startDateEpochDay = LocalDate.of(2027, 2, 1).toEpochDay(),
            recurrenceType = RecurrenceType.CUSTOM_DAYS,
            recurrenceInterval = 3
        )
        val customOccs = RecurrenceEngine.expandSingleEvent(
            custom,
            LocalDate.of(2027, 2, 1),
            LocalDate.of(2027, 2, 10)
        )
        assertEquals(
            listOf(
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 2, 4),
                LocalDate.of(2027, 2, 7),
                LocalDate.of(2027, 2, 10)
            ),
            customOccs.map { it.occurrenceDate }
        )
    }

    @Test
    fun monthlyAndYearlyRecurrenceClampMonthEndAndLeapDays() {
        val monthlyEnd = CalendarEventEntity(
            id = 4,
            title = "Month End Review",
            startDateEpochDay = LocalDate.of(2027, 1, 31).toEpochDay(),
            recurrenceType = RecurrenceType.MONTHLY
        )
        val monthlyOccs = RecurrenceEngine.expandSingleEvent(
            monthlyEnd,
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 4, 30)
        )
        assertEquals(
            listOf(
                LocalDate.of(2027, 1, 31),
                LocalDate.of(2027, 2, 28),
                LocalDate.of(2027, 3, 31),
                LocalDate.of(2027, 4, 30)
            ),
            monthlyOccs.map { it.occurrenceDate }
        )

        val leapBirthday = CalendarEventEntity(
            id = 5,
            title = "Leap Day Birthday",
            category = EventCategory.BIRTHDAY,
            startDateEpochDay = LocalDate.of(2024, 2, 29).toEpochDay(),
            recurrenceType = RecurrenceType.YEARLY
        )
        val yearlyOccs = RecurrenceEngine.expandSingleEvent(
            leapBirthday,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2028, 12, 31)
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2027, 2, 28),
                LocalDate.of(2028, 2, 29)
            ),
            yearlyOccs.map { it.occurrenceDate }
        )
    }

    @Test
    fun backupRestoreRoundTripPreservesEvents() {
        val sample = listOf(
            CalendarEventEntity(
                id = 10,
                title = "අලුත් අවුරුදු උත්සවය",
                notes = "කිරිබත් සහ කැවිලි",
                startDateEpochDay = LocalDate.of(2027, 4, 14).toEpochDay(),
                category = EventCategory.PERSONAL,
                recurrenceType = RecurrenceType.YEARLY
            )
        )
        val exported = BackupRestoreManager.exportToJson(sample)
        val restored = BackupRestoreManager.importFromJson(exported)
        assertTrue(restored.isSuccess)
        val list = restored.getOrThrow()
        assertEquals(1, list.size)
        assertEquals("අලුත් අවුරුදු උත්සවය", list.first().title)
        assertEquals(RecurrenceType.YEARLY, list.first().recurrenceType)
    }
}
