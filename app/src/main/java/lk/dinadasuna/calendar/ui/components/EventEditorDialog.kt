package lk.dinadasuna.calendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.EventCategory
import lk.dinadasuna.calendar.data.model.RecurrenceType
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.ui.theme.EventColorSwatches
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EventEditorDialog(
    initialDate: LocalDate,
    existingEvent: CalendarEventEntity? = null,
    onDismiss: () -> Unit,
    onSave: (CalendarEventEntity) -> Unit,
    onDelete: ((CalendarEventEntity) -> Unit)? = null
) {
    val strings = LocalStrings.current

    var title by remember { mutableStateOf(existingEvent?.title ?: "") }
    var notes by remember { mutableStateOf(existingEvent?.notes ?: "") }
    var date by remember { mutableStateOf(existingEvent?.startDate ?: initialDate) }
    var isAllDay by remember { mutableStateOf(existingEvent?.isAllDay ?: false) }
    var startMinutes by remember { mutableIntStateOf(existingEvent?.startTimeMinutes ?: (9 * 60)) }
    var endMinutes by remember { mutableIntStateOf(existingEvent?.endTimeMinutes ?: (10 * 60)) }
    var category by remember { mutableStateOf(existingEvent?.category ?: EventCategory.PERSONAL) }
    var colorArgb by remember { mutableLongStateOf(existingEvent?.colorArgb ?: EventColorSwatches.first()) }
    var recurrenceType by remember { mutableStateOf(existingEvent?.recurrenceType ?: RecurrenceType.NONE) }
    var customIntervalText by remember { mutableStateOf((existingEvent?.recurrenceInterval ?: 2).toString()) }
    var recurrenceEndDate by remember { mutableStateOf(existingEvent?.recurrenceEndDate) }
    var reminderMinutes by remember {
        mutableIntStateOf(
            if (existingEvent?.isReminderEnabled == false) -1
            else existingEvent?.reminderMinutesBefore ?: 30
        )
    }
    var showTitleError by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showRecurrenceEndPicker by remember { mutableStateOf(false) }
    var pickingStartTime by remember { mutableStateOf(false) }
    var pickingEndTime by remember { mutableStateOf(false) }

    if (showDeleteConfirm && existingEvent != null && onDelete != null) {
        DeleteEventConfirmDialog(
            eventTitle = existingEvent.title,
            onDismiss = { showDeleteConfirm = false },
            onConfirmDelete = {
                onDelete(existingEvent)
                onDismiss()
            }
        )
    }

    if (showStartDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        if (recurrenceEndDate != null && recurrenceEndDate!!.isBefore(date)) {
                            recurrenceEndDate = null
                        }
                    }
                    showStartDatePicker = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showRecurrenceEndPicker) {
        val seedDate = recurrenceEndDate ?: date.plusMonths(3)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = seedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showRecurrenceEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        recurrenceEndDate = if (picked.isBefore(date)) date else picked
                    }
                    showRecurrenceEndPicker = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showRecurrenceEndPicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (pickingStartTime) {
        TimePickerModalDialog(
            title = strings.startTime,
            initialMinutes = startMinutes,
            onDismiss = { pickingStartTime = false },
            onConfirm = { picked ->
                startMinutes = picked
                if (endMinutes <= startMinutes) {
                    endMinutes = (startMinutes + 60).coerceAtMost(23 * 60 + 55)
                }
                pickingStartTime = false
            }
        )
    }

    if (pickingEndTime) {
        TimePickerModalDialog(
            title = strings.endTime,
            initialMinutes = endMinutes,
            onDismiss = { pickingEndTime = false },
            onConfirm = { picked ->
                endMinutes = picked.coerceAtLeast((startMinutes + 5).coerceAtMost(23 * 60 + 55))
                pickingEndTime = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existingEvent == null) strings.addEvent else strings.editEvent,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (existingEvent != null && onDelete != null) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) showTitleError = false
                    },
                    label = { Text(strings.titleLabel) },
                    isError = showTitleError,
                    supportingText = if (showTitleError) {
                        { Text(strings.eventTitleRequired) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.notesLabel) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Interactive Date Picker Card (tap to open Material 3 DatePicker, or use +/- quick steppers)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showStartDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = strings.dateLabel,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = strings.dateLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = strings.formatDateFull(date),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { date = date.minusDays(1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = null)
                            }
                            IconButton(onClick = { date = date.plusDays(1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                            }
                        }
                    }
                }

                // All-day toggle & Material 3 Time Picker triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.allDay, style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isAllDay, onCheckedChange = { isAllDay = it })
                }

                if (!isAllDay) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TimePickerTriggerCard(
                            label = strings.startTime,
                            minutes = startMinutes,
                            onClick = { pickingStartTime = true },
                            modifier = Modifier.weight(1f)
                        )
                        TimePickerTriggerCard(
                            label = strings.endTime,
                            minutes = endMinutes,
                            onClick = { pickingEndTime = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Event Category
                Text(strings.categoryLabel, style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EventCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = {
                                category = item
                                if (existingEvent == null) {
                                    colorArgb = item.defaultColorArgb
                                }
                            },
                            label = { Text(strings.eventCategoryLabel(item)) }
                        )
                    }
                }

                // Event Color Picker
                Text(strings.colorLabel, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EventColorSwatches.forEach { swatch ->
                        val selected = colorArgb == swatch
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .then(
                                    if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { colorArgb = swatch },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Recurrence
                Text(strings.recurrenceLabel, style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RecurrenceType.entries.forEach { rec ->
                        FilterChip(
                            selected = recurrenceType == rec,
                            onClick = {
                                recurrenceType = rec
                                if (rec == RecurrenceType.NONE) recurrenceEndDate = null
                            },
                            label = { Text(strings.recurrenceLabel(rec)) }
                        )
                    }
                }

                if (recurrenceType == RecurrenceType.CUSTOM_DAYS) {
                    OutlinedTextField(
                        value = customIntervalText,
                        onValueChange = { input ->
                            customIntervalText = input.filter { it.isDigit() }.take(3)
                        },
                        label = { Text(strings.customDaysInterval) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (recurrenceType != RecurrenceType.NONE) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showRecurrenceEndPicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = recurrenceEndDate?.let { strings.formatDateShort(it) } ?: "∞",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (recurrenceEndDate != null) {
                                IconButton(
                                    onClick = { recurrenceEndDate = null },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // Reminder lead time
                Text(strings.reminderLabel, style = MaterialTheme.typography.titleSmall)
                val reminderOptions = listOf(
                    -1 to strings.noReminder,
                    0 to strings.atTime,
                    15 to strings.minutesBefore(15),
                    30 to strings.minutesBefore(30),
                    60 to strings.oneHourBefore,
                    1440 to strings.oneDayBefore
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reminderOptions.forEach { (mins, label) ->
                        FilterChip(
                            selected = reminderMinutes == mins,
                            onClick = { reminderMinutes = mins },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.cancel)
                    }
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                showTitleError = true
                                return@Button
                            }
                            val interval = if (recurrenceType == RecurrenceType.CUSTOM_DAYS) {
                                customIntervalText.toIntOrNull()?.coerceIn(1, 365) ?: 2
                            } else 1
                            onSave(
                                CalendarEventEntity(
                                    id = existingEvent?.id ?: 0L,
                                    title = title.trim(),
                                    notes = notes.trim(),
                                    startDateEpochDay = date.toEpochDay(),
                                    startTimeMinutes = startMinutes,
                                    endTimeMinutes = endMinutes,
                                    isAllDay = isAllDay,
                                    category = category,
                                    colorArgb = colorArgb,
                                    recurrenceType = recurrenceType,
                                    recurrenceInterval = interval,
                                    recurrenceEndDateEpochDay = recurrenceEndDate?.toEpochDay(),
                                    reminderMinutesBefore = if (reminderMinutes < 0) 0 else reminderMinutes,
                                    isReminderEnabled = reminderMinutes >= 0,
                                    createdAtMillis = existingEvent?.createdAtMillis ?: System.currentTimeMillis()
                                )
                            )
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.save)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimePickerTriggerCard(
    label: String,
    minutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatTimeMinutes(minutes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerModalDialog(
    title: String,
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val strings = LocalStrings.current
    val state = rememberTimePickerState(
        initialHour = (initialMinutes / 60).coerceIn(0, 23),
        initialMinute = (initialMinutes % 60).coerceIn(0, 59),
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text(strings.save, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
