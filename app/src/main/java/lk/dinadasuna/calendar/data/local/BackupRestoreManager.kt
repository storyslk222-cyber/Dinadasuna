package lk.dinadasuna.calendar.data.local

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import lk.dinadasuna.calendar.data.model.CalendarEventEntity

@Serializable
data class DinadasunaBackupPayload(
    val backupFormatVersion: Int = 1,
    val appVersion: String = "1.0.0",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val events: List<CalendarEventEntity>
)

/**
 * Privacy-first offline JSON backup & restore serializer.
 * Zero unauthorized cloud uploads; users export and import locally via Android SAF.
 */
object BackupRestoreManager {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportToJson(events: List<CalendarEventEntity>): String {
        val payload = DinadasunaBackupPayload(events = events)
        return json.encodeToString(payload)
    }

    fun importFromJson(rawJson: String): Result<List<CalendarEventEntity>> = runCatching {
        val payload = json.decodeFromString<DinadasunaBackupPayload>(rawJson)
        require(payload.backupFormatVersion == 1) {
            "Unsupported backup format version: ${payload.backupFormatVersion}"
        }
        payload.events.map { it.copy(id = 0L) }
    }
}
