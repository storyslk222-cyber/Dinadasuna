package lk.dinadasuna.calendar.data.repository

import kotlinx.coroutines.flow.Flow
import lk.dinadasuna.calendar.data.local.EventDao
import lk.dinadasuna.calendar.data.model.CalendarEventEntity

class EventRepository(private val dao: EventDao) {
    val allEvents: Flow<List<CalendarEventEntity>> = dao.observeAllEvents()

    suspend fun getAllOnce(): List<CalendarEventEntity> = dao.getAllEventsOnce()

    suspend fun saveEvent(event: CalendarEventEntity): Long {
        val now = System.currentTimeMillis()
        return if (event.id == 0L) {
            dao.insertEvent(event.copy(createdAtMillis = now, updatedAtMillis = now))
        } else {
            dao.updateEvent(event.copy(updatedAtMillis = now))
            event.id
        }
    }

    suspend fun deleteEvent(event: CalendarEventEntity) {
        dao.deleteEvent(event)
    }

    suspend fun replaceAll(events: List<CalendarEventEntity>) {
        dao.replaceAll(events)
    }
}
