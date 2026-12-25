package lk.dinadasuna.calendar.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import lk.dinadasuna.calendar.data.local.DinadasunaDatabase
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.notifications.ReminderScheduler
import java.time.Duration
import java.util.concurrent.TimeUnit

/**
 * Periodically refreshes all 5 Jetpack Glance Home Screen Widgets and ensures upcoming
 * personal, Poya, and holiday reminders remain scheduled around Sri Lanka midnight.
 */
class MidnightRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = DinadasunaDatabase.getInstance(applicationContext)
            val prefs = PreferencesRepository(applicationContext).getSnapshot()
            val holidays = HolidayRepository(applicationContext).holidays.value
            val events = db.eventDao().getAllEventsOnce()

            ReminderScheduler(applicationContext).rescheduleAll(events, holidays, prefs)
            WidgetUpdater.updateAllWidgets(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "dinadasuna_daily_midnight_refresh"

        fun scheduleDaily(context: Context) {
            val nowSlst = CalendarEngine.nowInSriLanka()
            val nextMidnight = nowSlst.toLocalDate().plusDays(1)
                .atTime(0, 2)
                .atZone(CalendarEngine.SRI_LANKA_ZONE)
            val initialDelayMinutes = Duration.between(nowSlst, nextMidnight)
                .toMinutes()
                .coerceAtLeast(1L)

            val request = PeriodicWorkRequestBuilder<MidnightRefreshWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
