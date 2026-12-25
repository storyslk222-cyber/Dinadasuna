package lk.dinadasuna.calendar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.EventCategory
import lk.dinadasuna.calendar.data.model.RecurrenceType

class DinadasunaTypeConverters {
    @TypeConverter
    fun fromCategory(value: EventCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): EventCategory =
        EventCategory.entries.firstOrNull { it.name == value } ?: EventCategory.PERSONAL

    @TypeConverter
    fun fromRecurrence(value: RecurrenceType): String = value.name

    @TypeConverter
    fun toRecurrence(value: String): RecurrenceType =
        RecurrenceType.entries.firstOrNull { it.name == value } ?: RecurrenceType.NONE
}

@Database(
    entities = [CalendarEventEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DinadasunaTypeConverters::class)
abstract class DinadasunaDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: DinadasunaDatabase? = null

        fun getInstance(context: Context): DinadasunaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DinadasunaDatabase::class.java,
                    "dinadasuna_calendar.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
