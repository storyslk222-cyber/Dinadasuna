package lk.dinadasuna.calendar.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import lk.dinadasuna.calendar.DinadasunaApp
import lk.dinadasuna.calendar.billing.BillingState
import lk.dinadasuna.calendar.data.local.BackupRestoreManager
import lk.dinadasuna.calendar.data.model.AccentPreset
import lk.dinadasuna.calendar.data.model.AppLanguage
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.CalendarViewMode
import lk.dinadasuna.calendar.data.model.EventOccurrence
import lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption
import lk.dinadasuna.calendar.data.model.FontScaleOption
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.HolidayDatasetMetadata
import lk.dinadasuna.calendar.data.model.LunarDatasetMetadata
import lk.dinadasuna.calendar.data.model.MoonPhaseEvent
import lk.dinadasuna.calendar.data.model.SriLankanHoliday
import lk.dinadasuna.calendar.data.model.ThemeMode
import lk.dinadasuna.calendar.data.model.UserPreferences
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.domain.RecurrenceEngine
import lk.dinadasuna.calendar.localization.LocalizationProvider
import lk.dinadasuna.calendar.widget.WidgetUpdater
import java.time.LocalDate
import java.time.YearMonth

data class DinadasunaUiState(
    val today: LocalDate = CalendarEngine.todayInSriLanka(),
    val selectedDate: LocalDate = CalendarEngine.todayInSriLanka(),
    val currentMonth: YearMonth = YearMonth.from(CalendarEngine.todayInSriLanka()),
    val viewMode: CalendarViewMode = CalendarViewMode.MONTHLY,
    val preferences: UserPreferences = UserPreferences(),
    val allEvents: List<CalendarEventEntity> = emptyList(),
    val allHolidays: List<SriLankanHoliday> = emptyList(),
    val holidayMetadata: HolidayDatasetMetadata? = null,
    val lunarPhases: List<MoonPhaseEvent> = emptyList(),
    val lunarMetadata: LunarDatasetMetadata? = null,
    val billingState: BillingState = BillingState(),
    val snackbarMessage: String? = null
) {
    val nextPoya: SriLankanHoliday?
        get() = allHolidays.firstOrNull { !it.date.isBefore(today) && it.isPoya }

    val nextPublicHoliday: SriLankanHoliday?
        get() = allHolidays.firstOrNull { !it.date.isBefore(today) && it.isPublic }

    val todaysEvents: List<EventOccurrence>
        get() = RecurrenceEngine.expandEventsInRange(allEvents, today, today)

    val selectedDateEvents: List<EventOccurrence>
        get() = RecurrenceEngine.expandEventsInRange(allEvents, selectedDate, selectedDate)

    val upcomingEvents: List<EventOccurrence>
        get() = RecurrenceEngine.expandEventsInRange(allEvents, today, today.plusDays(90))

    fun filteredHolidaysForDate(date: LocalDate): List<SriLankanHoliday> =
        allHolidays.filter { h ->
            h.date == date && h.classifications.any { it in preferences.visibleHolidayCategories }
        }

    fun isYearVerified(year: Int): Boolean =
        holidayMetadata?.verifiedYears?.contains(year) == true

    fun phasesForDate(date: LocalDate): List<MoonPhaseEvent> =
        lunarPhases.filter { it.date == date }
}

class DinadasunaViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as DinadasunaApp).container
    private val eventRepo = container.eventRepository
    private val prefsRepo = container.preferencesRepository
    private val holidayRepo = container.holidayRepository
    private val lunarRepo = container.lunarRepository
    private val reminderScheduler = container.reminderScheduler
    private val billingManager = container.billingManager

    private val _selectedDate = MutableStateFlow(CalendarEngine.todayInSriLanka())
    private val _currentMonth = MutableStateFlow(YearMonth.from(CalendarEngine.todayInSriLanka()))
    private val _viewMode = MutableStateFlow(CalendarViewMode.MONTHLY)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val _navigationRequest = MutableStateFlow<Pair<String, LocalDate?>?>(null)
    val navigationRequest: StateFlow<Pair<String, LocalDate?>?> = _navigationRequest.asStateFlow()

    val uiState: StateFlow<DinadasunaUiState> = combine(
        prefsRepo.preferencesFlow,
        eventRepo.allEvents,
        holidayRepo.holidays,
        holidayRepo.metadata,
        combine(_selectedDate, _currentMonth, _viewMode, _snackbarMessage, billingManager.billingState) { sDate, cMonth, vMode, snack, billing ->
            NavSlice(sDate, cMonth, vMode, snack, billing)
        }
    ) { prefs, events, holidays, meta, nav ->
        DinadasunaUiState(
            today = CalendarEngine.todayInSriLanka(),
            selectedDate = nav.selectedDate,
            currentMonth = nav.currentMonth,
            viewMode = nav.viewMode,
            preferences = prefs,
            allEvents = events,
            allHolidays = holidays,
            holidayMetadata = meta,
            lunarPhases = lunarRepo.phases,
            lunarMetadata = lunarRepo.metadata,
            billingState = nav.billingState,
            snackbarMessage = nav.snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DinadasunaUiState(
            allHolidays = holidayRepo.holidays.value,
            holidayMetadata = holidayRepo.metadata.value,
            lunarPhases = lunarRepo.phases,
            lunarMetadata = lunarRepo.metadata
        )
    )

    init {
        viewModelScope.launch {
            combine(eventRepo.allEvents, holidayRepo.holidays, prefsRepo.preferencesFlow) { events, holidays, prefs ->
                Triple(events, holidays, prefs)
            }.collect { (events, holidays, prefs) ->
                withContext(Dispatchers.IO) {
                    reminderScheduler.rescheduleAll(events, holidays, prefs)
                    WidgetUpdater.updateAllWidgets(getApplication())
                }
            }
        }
    }

    private data class NavSlice(
        val selectedDate: LocalDate,
        val currentMonth: YearMonth,
        val viewMode: CalendarViewMode,
        val snackbar: String?,
        val billingState: BillingState
    )

    fun consumeNavigationRequest() {
        _navigationRequest.value = null
    }

    fun handleDeepLink(tab: String?, dateIso: String?) {
        val parsedDate = dateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (parsedDate != null) {
            _selectedDate.value = parsedDate
            _currentMonth.value = YearMonth.from(parsedDate)
        }
        if (!tab.isNullOrBlank()) {
            _navigationRequest.value = tab to parsedDate
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _currentMonth.value = YearMonth.from(date)
    }

    fun setMonth(yearMonth: YearMonth) {
        _currentMonth.value = yearMonth
    }

    fun jumpToToday() {
        val today = CalendarEngine.todayInSriLanka()
        _selectedDate.value = today
        _currentMonth.value = YearMonth.from(today)
    }

    fun setViewMode(mode: CalendarViewMode) {
        _viewMode.value = mode
    }

    fun openDateOnCalendar(date: LocalDate) {
        _selectedDate.value = date
        _currentMonth.value = YearMonth.from(date)
        _viewMode.value = CalendarViewMode.MONTHLY
        _navigationRequest.value = "calendar" to date
    }

    // Event CRUD
    fun saveEvent(event: CalendarEventEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            eventRepo.saveEvent(event)
            val strings = LocalizationProvider.getStrings(uiState.value.preferences.language)
            _snackbarMessage.value = strings.eventSavedToast
        }
    }

    fun deleteEvent(event: CalendarEventEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            eventRepo.deleteEvent(event)
            reminderScheduler.cancelEventReminder(event.id)
            val strings = LocalizationProvider.getStrings(uiState.value.preferences.language)
            _snackbarMessage.value = strings.eventDeletedToast
        }
    }

    // Preferences
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(language) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    fun setAccentPreset(preset: AccentPreset) = viewModelScope.launch { prefsRepo.setAccentPreset(preset) }
    fun setShowMonthlyPhotos(enabled: Boolean) = viewModelScope.launch { prefsRepo.setShowMonthlyPhotos(enabled) }
    fun setFontScale(scale: FontScaleOption) = viewModelScope.launch { prefsRepo.setFontScale(scale) }
    fun setFirstDayOfWeek(option: FirstDayOfWeekOption) = viewModelScope.launch { prefsRepo.setFirstDayOfWeek(option) }
    fun toggleHolidayCategory(cat: HolidayClassification) = viewModelScope.launch { prefsRepo.toggleHolidayCategory(cat) }

    fun updateReminderPreferences(
        eventEnabled: Boolean? = null,
        birthdayEnabled: Boolean? = null,
        anniversaryEnabled: Boolean? = null,
        poyaEnabled: Boolean? = null,
        holidayEnabled: Boolean? = null,
        hour: Int? = null,
        minute: Int? = null
    ) = viewModelScope.launch {
        prefsRepo.setReminderPreference(
            eventEnabled = eventEnabled,
            birthdayEnabled = birthdayEnabled,
            anniversaryEnabled = anniversaryEnabled,
            poyaEnabled = poyaEnabled,
            holidayEnabled = holidayEnabled,
            hour = hour,
            minute = minute
        )
    }

    fun hasNotificationPermission(): Boolean = reminderScheduler.hasNotificationPermission()

    fun sendTestNotification() {
        val prefs = uiState.value.preferences
        val strings = LocalizationProvider.getStrings(prefs.language)
        val ok = reminderScheduler.sendTestNotification(prefs)
        _snackbarMessage.value = if (ok) strings.testNotifSent else strings.notificationPermTitle
    }

    // Local Offline Backup & Restore (SAF)
    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val strings = LocalizationProvider.getStrings(uiState.value.preferences.language)
            val result = runCatching {
                val events = eventRepo.getAllOnce()
                val jsonText = BackupRestoreManager.exportToJson(events)
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(jsonText.toByteArray(Charsets.UTF_8))
                } ?: error("Cannot open output stream")
            }
            _snackbarMessage.value = if (result.isSuccess) strings.backupExportSuccess else strings.backupError
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val strings = LocalizationProvider.getStrings(uiState.value.preferences.language)
            val result = runCatching {
                val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()
                    ?.use { it.readText() } ?: error("Cannot open input stream")
                val events = BackupRestoreManager.importFromJson(raw).getOrThrow()
                eventRepo.replaceAll(events)
                events.size
            }
            _snackbarMessage.value = result.fold(
                onSuccess = { count -> strings.backupImportSuccess(count) },
                onFailure = { strings.backupError }
            )
        }
    }

    fun importHolidayDatasetUpdateFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val strings = LocalizationProvider.getStrings(uiState.value.preferences.language)
            val result = runCatching {
                val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()
                    ?.use { it.readText() } ?: error("Cannot open input stream")
                holidayRepo.importVersionedHolidayUpdate(raw).getOrThrow()
            }
            _snackbarMessage.value = result.fold(
                onSuccess = { meta -> strings.holidayUpdateSuccess(meta.datasetVersion) },
                onFailure = { strings.holidayUpdateError }
            )
        }
    }
}
