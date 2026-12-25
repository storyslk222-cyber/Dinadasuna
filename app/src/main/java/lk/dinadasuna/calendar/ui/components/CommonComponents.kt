package lk.dinadasuna.calendar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.MoonPhaseType
import lk.dinadasuna.calendar.data.model.ThemeMode
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.ui.theme.HolidayIndicatorColors
import java.time.YearMonth
import java.util.Locale

fun formatTimeMinutes(totalMinutes: Int): String {
    val safe = totalMinutes.coerceIn(0, 23 * 60 + 59)
    val hour24 = safe / 60
    val min = safe % 60
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%02d:%02d %s", hour12, min, amPm)
}

@Composable
fun isAppInDarkTheme(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/**
 * Custom vector Canvas rendering for all 4 primary verified Moon Phases
 * (Full Moon, New Moon, First Quarter, Last Quarter).
 */
@Composable
fun MoonPhaseIcon(
    phase: MoonPhaseType,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    goldColor: Color = HolidayIndicatorColors.PoyaGoldLight
) {
    val strokeColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f - 1.5f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val oval = Rect(
            left = center.x - radius,
            top = center.y - radius,
            right = center.x + radius,
            bottom = center.y + radius
        )
        when (phase) {
            MoonPhaseType.FULL_MOON -> {
                drawCircle(color = goldColor, radius = radius, center = center)
                drawCircle(
                    color = goldColor.copy(alpha = 0.35f),
                    radius = radius + 1.5f,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
            }
            MoonPhaseType.NEW_MOON -> {
                drawCircle(color = strokeColor.copy(alpha = 0.2f), radius = radius, center = center)
                drawCircle(color = strokeColor, radius = radius, center = center, style = Stroke(width = 1.8f))
            }
            MoonPhaseType.FIRST_QUARTER -> {
                drawCircle(color = strokeColor.copy(alpha = 0.18f), radius = radius, center = center)
                drawArc(
                    color = goldColor,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = oval.topLeft,
                    size = Size(oval.width, oval.height)
                )
                drawCircle(color = goldColor.copy(alpha = 0.7f), radius = radius, center = center, style = Stroke(width = 1.4f))
            }
            MoonPhaseType.LAST_QUARTER -> {
                drawCircle(color = strokeColor.copy(alpha = 0.18f), radius = radius, center = center)
                drawArc(
                    color = goldColor,
                    startAngle = 90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = oval.topLeft,
                    size = Size(oval.width, oval.height)
                )
                drawCircle(color = goldColor.copy(alpha = 0.7f), radius = radius, center = center, style = Stroke(width = 1.4f))
            }
        }
    }
}

/**
 * Accessible holiday classification chip combining distinct color dot/moon icon + readable text label.
 */
@Composable
fun HolidayClassificationBadge(
    classification: HolidayClassification,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val accent = HolidayIndicatorColors.forClassification(classification, isDark)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = if (isDark) 0.22f else 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (classification == HolidayClassification.POYA) {
                MoonPhaseIcon(
                    phase = MoonPhaseType.FULL_MOON,
                    size = 10.dp,
                    goldColor = accent
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Text(
                text = strings.classificationLabel(classification),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HolidayClassificationsRow(
    classifications: Set<HolidayClassification>,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        classifications.forEach { classification ->
            HolidayClassificationBadge(classification = classification, isDark = isDark)
        }
    }
}

@Composable
fun MonthYearPickerDialog(
    initialMonth: YearMonth,
    onDismiss: () -> Unit,
    onSelect: (YearMonth) -> Unit
) {
    val strings = LocalStrings.current
    var selectedYear by remember { mutableIntStateOf(initialMonth.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.jumpToMonthYear,
                    style = MaterialTheme.typography.titleLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (selectedYear > 1950) selectedYear-- }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = selectedYear.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (CalendarEngine.isLeapYear(selectedYear)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = strings.leapYearBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    IconButton(onClick = { if (selectedYear < 2100) selectedYear++ }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..12).chunked(3).forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMonths.forEach { month ->
                            val isSelected = selectedYear == initialMonth.year && month == initialMonth.monthValue
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelect(YearMonth.of(selectedYear, month))
                                        onDismiss()
                                    }
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(12.dp)
                                            )
                                        } else Modifier
                                    ),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = strings.monthName(month),
                                    style = MaterialTheme.typography.labelLarge,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(2026, 2027, 2028).forEach { quickYear ->
                        TextButton(onClick = { selectedYear = quickYear }) {
                            Text(
                                text = quickYear.toString(),
                                fontWeight = if (selectedYear == quickYear) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close)
            }
        }
    )
}

@Composable
fun DeleteEventConfirmDialog(
    eventTitle: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.confirmDeleteTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = eventTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.confirmDeleteMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirmDelete()
                onDismiss()
            }) {
                Text(strings.delete, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
