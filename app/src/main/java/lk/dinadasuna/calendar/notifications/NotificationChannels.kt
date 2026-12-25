package lk.dinadasuna.calendar.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val CHANNEL_EVENTS = "dinadasuna_events"
    const val CHANNEL_MILESTONES = "dinadasuna_milestones"
    const val CHANNEL_POYA = "dinadasuna_poya"
    const val CHANNEL_HOLIDAYS = "dinadasuna_holidays"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val channels = listOf(
            NotificationChannel(
                CHANNEL_EVENTS,
                "සිදුවීම් සිහි කැඳවීම් / Event Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Personal events, work schedules, appointments, and tasks"
            },
            NotificationChannel(
                CHANNEL_MILESTONES,
                "උපන්දින සහ සංවත්සර / Birthdays & Anniversaries",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Birthday and anniversary reminders"
            },
            NotificationChannel(
                CHANNEL_POYA,
                "පෝය දින සිහි කැඳවීම් / Poya Day Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Verified Sri Lankan Full Moon Poya Day notifications"
            },
            NotificationChannel(
                CHANNEL_HOLIDAYS,
                "නිවාඩු දින / Sri Lankan Holiday Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Official Sri Lankan Public, Bank, and Mercantile Holiday alerts"
            }
        )

        channels.forEach { manager.createNotificationChannel(it) }
    }
}
