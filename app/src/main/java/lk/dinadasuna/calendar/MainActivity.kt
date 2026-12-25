package lk.dinadasuna.calendar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.notifications.ReminderExtras
import lk.dinadasuna.calendar.ui.DinadasunaViewModel
import lk.dinadasuna.calendar.ui.components.EventEditorDialog
import lk.dinadasuna.calendar.ui.screens.EventsScreen
import lk.dinadasuna.calendar.ui.screens.HolidaysScreen
import lk.dinadasuna.calendar.ui.screens.HomeCalendarScreen
import lk.dinadasuna.calendar.ui.screens.RemindersScreen
import lk.dinadasuna.calendar.ui.screens.SettingsScreen
import lk.dinadasuna.calendar.ui.theme.DinadasunaTheme
import lk.dinadasuna.calendar.widget.WidgetExtras
import java.time.LocalDate

private enum class AppTab(val route: String, val icon: ImageVector) {
    CALENDAR("calendar", Icons.Rounded.CalendarMonth),
    EVENTS("events", Icons.AutoMirrored.Rounded.EventNote),
    HOLIDAYS("holidays", Icons.Rounded.Celebration),
    REMINDERS("reminders", Icons.Rounded.NotificationsActive),
    SETTINGS("settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: DinadasunaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dispatchDeepLink(intent)

        setContent {
            DinadasunaRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        dispatchDeepLink(intent)
    }

    private fun dispatchDeepLink(intent: Intent?) {
        if (intent == null) return
        val tab = intent.getStringExtra(WidgetExtras.EXTRA_OPEN_TAB)
        val dateIso = intent.getStringExtra(WidgetExtras.EXTRA_TARGET_DATE)
            ?: intent.getStringExtra(ReminderExtras.EXTRA_TARGET_DATE)
        if (tab != null || dateIso != null) {
            viewModel.handleDeepLink(tab, dateIso)
        }
    }
}

@Composable
private fun DinadasunaRoot(viewModel: DinadasunaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val navRequest by viewModel.navigationRequest.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AppTab.CALENDAR) }
    var editorTargetDate by remember { mutableStateOf<LocalDate?>(null) }
    var editingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }

    LaunchedEffect(navRequest) {
        navRequest?.let { (route, _) ->
            activeTab = AppTab.entries.firstOrNull { it.route == route } ?: AppTab.CALENDAR
            viewModel.consumeNavigationRequest()
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    DinadasunaTheme(
        preferences = uiState.preferences,
        activeMonthNumber = uiState.currentMonth.monthValue
    ) {
        val strings = LocalStrings.current

        if (editorTargetDate != null) {
            EventEditorDialog(
                initialDate = editorTargetDate!!,
                existingEvent = editingEvent,
                onDismiss = {
                    editorTargetDate = null
                    editingEvent = null
                },
                onSave = { event -> viewModel.saveEvent(event) },
                onDelete = { event -> viewModel.deleteEvent(event) }
            )
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (activeTab == AppTab.CALENDAR || activeTab == AppTab.EVENTS) {
                    FloatingActionButton(
                        onClick = {
                            editingEvent = null
                            editorTargetDate = uiState.selectedDate
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.addEvent
                        )
                    }
                }
            },
            bottomBar = {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val label = when (tab) {
                                AppTab.CALENDAR -> strings.navCalendar
                                AppTab.EVENTS -> strings.navEvents
                                AppTab.HOLIDAYS -> strings.navHolidays
                                AppTab.REMINDERS -> strings.navReminders
                                AppTab.SETTINGS -> strings.navSettings
                            }
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(imageVector = tab.icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
                when (activeTab) {
                    AppTab.CALENDAR -> HomeCalendarScreen(
                        uiState = uiState,
                        onSelectDate = viewModel::selectDate,
                        onMonthChanged = viewModel::setMonth,
                        onJumpToToday = viewModel::jumpToToday,
                        onChangeViewMode = viewModel::setViewMode,
                        onAddEventForDate = { date ->
                            editingEvent = null
                            editorTargetDate = date
                        },
                        onEditEvent = { event ->
                            editingEvent = event
                            editorTargetDate = event.startDate
                        },
                        onOpenHolidayDate = viewModel::openDateOnCalendar
                    )

                    AppTab.EVENTS -> EventsScreen(
                        uiState = uiState,
                        onAddEvent = { date ->
                            editingEvent = null
                            editorTargetDate = date
                        },
                        onEditEvent = { event ->
                            editingEvent = event
                            editorTargetDate = event.startDate
                        },
                        onDeleteEvent = viewModel::deleteEvent
                    )

                    AppTab.HOLIDAYS -> HolidaysScreen(
                        uiState = uiState,
                        onOpenHolidayOnCalendar = viewModel::openDateOnCalendar
                    )

                    AppTab.REMINDERS -> RemindersScreen(
                        uiState = uiState,
                        hasNotificationPermission = viewModel::hasNotificationPermission,
                        onToggleReminder = { ev, bd, an, py, hl, hr, mn ->
                            viewModel.updateReminderPreferences(
                                eventEnabled = ev,
                                birthdayEnabled = bd,
                                anniversaryEnabled = an,
                                poyaEnabled = py,
                                holidayEnabled = hl,
                                hour = hr,
                                minute = mn
                            )
                        },
                        onSendTestNotification = viewModel::sendTestNotification
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onLanguageChange = viewModel::setLanguage,
                        onThemeModeChange = viewModel::setThemeMode,
                        onAccentPresetChange = viewModel::setAccentPreset,
                        onShowMonthlyPhotosChange = viewModel::setShowMonthlyPhotos,
                        onFontScaleChange = viewModel::setFontScale,
                        onFirstDayChange = viewModel::setFirstDayOfWeek,
                        onToggleHolidayFilter = viewModel::toggleHolidayCategory,
                        onOpenRemindersTab = { activeTab = AppTab.REMINDERS },
                        onPreviewMonthTheme = { monthNum ->
                            val targetYear = uiState.currentMonth.year
                            viewModel.openDateOnCalendar(LocalDate.of(targetYear, monthNum, 1))
                        },
                        onExportBackup = viewModel::exportBackupToUri,
                        onImportBackup = viewModel::importBackupFromUri,
                        onImportHolidayUpdate = viewModel::importHolidayDatasetUpdateFromUri
                    )
                }
            }
        }
    }
}
