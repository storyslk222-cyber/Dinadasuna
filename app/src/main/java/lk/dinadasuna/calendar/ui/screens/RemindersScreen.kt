package lk.dinadasuna.calendar.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.ui.DinadasunaUiState
import lk.dinadasuna.calendar.ui.components.formatTimeMinutes

@Composable
fun RemindersScreen(
    uiState: DinadasunaUiState,
    hasNotificationPermission: () -> Boolean,
    onToggleReminder: (
        event: Boolean?,
        birthday: Boolean?,
        anniversary: Boolean?,
        poya: Boolean?,
        holiday: Boolean?,
        hour: Int?,
        minute: Int?
    ) -> Unit,
    onSendTestNotification: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = uiState.preferences
    var permissionGranted by remember { mutableStateOf(hasNotificationPermission()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }

    val upcomingReminders = remember(uiState.upcomingEvents, uiState.allHolidays, uiState.today, prefs) {
        buildList {
            uiState.upcomingEvents
                .filter { it.event.isReminderEnabled }
                .take(5)
                .forEach { occ ->
                    add(Triple(occ.event.title, strings.formatDateShort(occ.occurrenceDate), strings.eventCategoryLabel(occ.event.category)))
                }
            if (prefs.poyaRemindersEnabled) {
                uiState.nextPoya?.let { poya ->
                    add(Triple(poya.localizedName(prefs.language), strings.formatDateShort(poya.date), strings.nextPoyaTitle))
                }
            }
            if (prefs.holidayRemindersEnabled) {
                uiState.nextPublicHoliday?.let { holiday ->
                    if (holiday.id != uiState.nextPoya?.id) {
                        add(Triple(holiday.localizedName(prefs.language), strings.formatDateShort(holiday.date), strings.nextHolidayTitle))
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "rem_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.navReminders,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.remindersHeaderSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Notification permission banner
        item(key = "perm_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (permissionGranted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (permissionGranted) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = if (permissionGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (permissionGranted) strings.permissionGranted else strings.notificationPermTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (!permissionGranted) {
                            Text(
                                text = strings.notificationPermDesc,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.grantPermission)
                        }
                    }
                }
            }
        }

        // Individual reminder category switches
        item(key = "toggles_card") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReminderToggleRow(
                        label = strings.eventRemindersToggle,
                        checked = prefs.eventRemindersEnabled,
                        onCheckedChange = { onToggleReminder(it, null, null, null, null, null, null) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ReminderToggleRow(
                        label = strings.birthdayRemindersToggle,
                        checked = prefs.birthdayRemindersEnabled,
                        onCheckedChange = { onToggleReminder(null, it, null, null, null, null, null) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ReminderToggleRow(
                        label = strings.anniversaryRemindersToggle,
                        checked = prefs.anniversaryRemindersEnabled,
                        onCheckedChange = { onToggleReminder(null, null, it, null, null, null, null) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ReminderToggleRow(
                        label = strings.poyaRemindersToggle,
                        checked = prefs.poyaRemindersEnabled,
                        onCheckedChange = { onToggleReminder(null, null, null, it, null, null, null) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ReminderToggleRow(
                        label = strings.holidayRemindersToggle,
                        checked = prefs.holidayRemindersEnabled,
                        onCheckedChange = { onToggleReminder(null, null, null, null, it, null, null) }
                    )
                }
            }
        }

        // Custom default Poya & Holiday reminder time
        item(key = "time_card") {
            val totalMins = prefs.dailyReminderHour * 60 + prefs.dailyReminderMinute
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = strings.defaultAlertTimeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${formatTimeMinutes(totalMins)} SLST",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = {
                                val next = (totalMins - 30).coerceAtLeast(0)
                                onToggleReminder(null, null, null, null, null, next / 60, next % 60)
                            }) {
                                Icon(Icons.Rounded.Remove, contentDescription = null)
                            }
                            IconButton(onClick = {
                                val next = (totalMins + 30).coerceAtMost(23 * 60 + 30)
                                onToggleReminder(null, null, null, null, null, next / 60, next % 60)
                            }) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                            }
                        }
                    }

                    Text(
                        text = strings.rebootPreservedNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FilledTonalButton(
                        onClick = {
                            if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.sendTestNotification)
                    }
                }
            }
        }

        // Active Upcoming Reminders List
        item(key = "upcoming_rem_hdr") {
            Text(
                text = strings.scheduledUpcomingTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(upcomingReminders) { (title, dateStr, badge) ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$dateStr • $badge",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
