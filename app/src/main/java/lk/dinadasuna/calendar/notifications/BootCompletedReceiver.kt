package lk.dinadasuna.calendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import lk.dinadasuna.calendar.data.local.DinadasunaDatabase
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.widget.MidnightRefreshWorker
import lk.dinadasuna.calendar.widget.WidgetUpdater

/**
 * Restores all scheduled personal event, Poya, and Sri Lankan holiday reminders after reboot
 * or app package update, and refreshes Glance widgets.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = DinadasunaDatabase.getInstance(context)
                val prefsRepo = PreferencesRepository(context)
                val holidayRepo = HolidayRepository(context)
                val scheduler = ReminderScheduler(context)

                val events = db.eventDao().getAllEventsOnce()
                val prefs = prefsRepo.getSnapshot()
                scheduler.rescheduleAll(events, holidayRepo.holidays.value, prefs)
                MidnightRefreshWorker.scheduleDaily(context)
                WidgetUpdater.updateAllWidgets(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
