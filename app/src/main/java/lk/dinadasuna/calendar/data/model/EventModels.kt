package lk.dinadasuna.calendar.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
enum class EventCategory(val defaultColorArgb: Long) {
    PERSONAL(0xFF0B6B4F),
    BIRTHDAY(0xFFD84374),
    ANNIVERSARY(0xFFC99A3B),
    APPOINTMENT(0xFF1976D2),
    WORK(0xFF5C6BC0),
    TASK(0xFF00897B),
    NOTE(0xFF7B5EA7)
}

@Serializable
enum class RecurrenceType {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
    CUSTOM_DAYS
}

@Serializable
@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val startDateEpochDay: Long,
    val startTimeMinutes: Int = 9 * 60, // 09:00 default
    val endTimeMinutes: Int = 10 * 60,  // 10:00 default
    val isAllDay: Boolean = false,
    val category: EventCategory = EventCategory.PERSONAL,
    val colorArgb: Long = EventCategory.PERSONAL.defaultColorArgb,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val recurrenceInterval: Int = 1,
    val recurrenceEndDateEpochDay: Long? = null,
    val reminderMinutesBefore: Int = 30,
    val isReminderEnabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val startDate: LocalDate get() = LocalDate.ofEpochDay(startDateEpochDay)
    val recurrenceEndDate: LocalDate? get() = recurrenceEndDateEpochDay?.let { LocalDate.ofEpochDay(it) }
}

data class EventOccurrence(
    val event: CalendarEventEntity,
    val occurrenceDate: LocalDate
)
