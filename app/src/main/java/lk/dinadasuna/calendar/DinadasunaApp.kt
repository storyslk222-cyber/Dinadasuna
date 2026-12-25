package lk.dinadasuna.calendar

import android.app.Application
import lk.dinadasuna.calendar.billing.PlayBillingArchitectureManager
import lk.dinadasuna.calendar.data.local.DinadasunaDatabase
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.data.repository.EventRepository
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.data.repository.LunarRepository
import lk.dinadasuna.calendar.notifications.NotificationChannels
import lk.dinadasuna.calendar.notifications.ReminderScheduler
import lk.dinadasuna.calendar.widget.MidnightRefreshWorker

class AppContainer(application: Application) {
    val database: DinadasunaDatabase = DinadasunaDatabase.getInstance(application)
    val eventRepository: EventRepository = EventRepository(database.eventDao())
    val preferencesRepository: PreferencesRepository = PreferencesRepository(application)
    val holidayRepository: HolidayRepository = HolidayRepository(application)
    val lunarRepository: LunarRepository = LunarRepository(application)
    val reminderScheduler: ReminderScheduler = ReminderScheduler(application)
    val billingManager: PlayBillingArchitectureManager = PlayBillingArchitectureManager(application)
}

class DinadasunaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        container = AppContainer(this)
        MidnightRefreshWorker.scheduleDaily(this)
    }
}
