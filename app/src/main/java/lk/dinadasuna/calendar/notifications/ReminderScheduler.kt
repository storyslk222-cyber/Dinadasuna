package lk.dinadasuna.calendar.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import lk.dinadasuna.calendar.MainActivity
import lk.dinadasuna.calendar.R
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.EventCategory
import lk.dinadasuna.calendar.data.model.SriLankanHoliday
import lk.dinadasuna.calendar.data.model.UserPreferences
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.domain.RecurrenceEngine
import lk.dinadasuna.calendar.localization.LocalizationProvider
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

object ReminderExtras {
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_CHANNEL = "extra_channel"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_TARGET_DATE = "extra_target_date"
}

/**
 * Schedules and restores local AlarmManager reminders for personal events, birthdays,
 * anniversaries, Poya days, and Sri Lankan holidays in Asia/Colombo time.
 * Uses setAndAllowWhileIdle so no privileged/invasive SCHEDULE_EXACT_ALARM permission is needed.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun rescheduleAll(
        events: List<CalendarEventEntity>,
        holidays: List<SriLankanHoliday>,
        prefs: UserPreferences
    ) {
        NotificationChannels.ensureCreated(context)
        val now = CalendarEngine.nowInSriLanka()
        val today = now.toLocalDate()
        val strings = LocalizationProvider.getStrings(prefs.language)

        // 1. Schedule next upcoming occurrence of each enabled personal event
        for (event in events) {
            val categoryEnabled = when (event.category) {
                EventCategory.BIRTHDAY -> prefs.birthdayRemindersEnabled
                EventCategory.ANNIVERSARY -> prefs.anniversaryRemindersEnabled
                else -> prefs.eventRemindersEnabled
            }
            if (!event.isReminderEnabled || !categoryEnabled || event.reminderMinutesBefore < 0) {
                cancelAlarm(eventRequestCode(event.id))
                continue
            }

            val nextOcc = RecurrenceEngine.nextOccurrenceOnOrAfter(event, today) ?: continue
            val eventTime = if (event.isAllDay) {
                LocalTime.of(prefs.dailyReminderHour, prefs.dailyReminderMinute)
            } else {
                LocalTime.of(
                    (event.startTimeMinutes / 60).coerceIn(0, 23),
                    (event.startTimeMinutes % 60).coerceIn(0, 59)
                )
            }
            val triggerZdt = ZonedDateTime.of(nextOcc.occurrenceDate, eventTime, CalendarEngine.SRI_LANKA_ZONE)
                .minusMinutes(event.reminderMinutesBefore.toLong())

            if (triggerZdt.isAfter(now)) {
                val channel = when (event.category) {
                    EventCategory.BIRTHDAY, EventCategory.ANNIVERSARY -> NotificationChannels.CHANNEL_MILESTONES
                    else -> NotificationChannels.CHANNEL_EVENTS
                }
                val body = buildString {
                    append(strings.eventCategoryLabel(event.category))
                    append(" • ")
                    append(strings.formatDateShort(nextOcc.occurrenceDate))
                    if (event.notes.isNotBlank()) {
                        append(" — ")
                        append(event.notes.take(80))
                    }
                }
                scheduleAlarm(
                    requestCode = eventRequestCode(event.id),
                    triggerAtMillis = triggerZdt.toInstant().toEpochMilli(),
                    title = event.title,
                    body = body,
                    channelId = channel,
                    targetDate = nextOcc.occurrenceDate
                )
            }
        }

        // 2. Schedule next 6 upcoming Poya & Holiday reminders
        val upcomingHolidays = holidays.filter { !it.date.isBefore(today) }.take(12)
        upcomingHolidays.forEachIndexed { idx, holiday ->
            val requestCode = 50_000 + idx
            val shouldSchedule = if (holiday.isPoya) prefs.poyaRemindersEnabled else prefs.holidayRemindersEnabled
            if (!shouldSchedule) {
                cancelAlarm(requestCode)
            } else {
                val triggerZdt = ZonedDateTime.of(
                    holiday.date,
                    LocalTime.of(prefs.dailyReminderHour, prefs.dailyReminderMinute),
                    CalendarEngine.SRI_LANKA_ZONE
                )
                if (triggerZdt.isAfter(now)) {
                    scheduleAlarm(
                        requestCode = requestCode,
                        triggerAtMillis = triggerZdt.toInstant().toEpochMilli(),
                        title = holiday.localizedName(prefs.language),
                        body = holiday.localizedDescription(prefs.language),
                        channelId = if (holiday.isPoya) NotificationChannels.CHANNEL_POYA else NotificationChannels.CHANNEL_HOLIDAYS,
                        targetDate = holiday.date
                    )
                }
            }
        }
    }

    fun cancelEventReminder(eventId: Long) {
        cancelAlarm(eventRequestCode(eventId))
    }

    fun sendTestNotification(prefs: UserPreferences): Boolean {
        NotificationChannels.ensureCreated(context)
        if (!hasNotificationPermission()) return false

        val strings = LocalizationProvider.getStrings(prefs.language)
        val today = CalendarEngine.todayInSriLanka()

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(ReminderExtras.EXTRA_TARGET_DATE, today.toString())
        }
        val contentPending = PendingIntent.getActivity(
            context,
            99_001,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_EVENTS)
            .setSmallIcon(R.drawable.ic_notification_calendar)
            .setContentTitle("${strings.appName} — ${strings.navReminders}")
            .setContentText(strings.formatDateFull(today))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(99_001, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun scheduleAlarm(
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        channelId: String,
        targetDate: LocalDate
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderExtras.EXTRA_TITLE, title)
            putExtra(ReminderExtras.EXTRA_BODY, body)
            putExtra(ReminderExtras.EXTRA_CHANNEL, channelId)
            putExtra(ReminderExtras.EXTRA_NOTIFICATION_ID, requestCode)
            putExtra(ReminderExtras.EXTRA_TARGET_DATE, targetDate.toString())
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
    }

    private fun cancelAlarm(requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager?.cancel(pending)
            pending.cancel()
        }
    }

    private fun eventRequestCode(eventId: Long): Int = 10_000 + (eventId.toInt() and 0x7FFF)
}
