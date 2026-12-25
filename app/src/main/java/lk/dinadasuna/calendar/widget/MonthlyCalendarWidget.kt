package lk.dinadasuna.calendar.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.localization.LocalizationProvider
import java.time.YearMonth

class MonthlyCalendarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val strings = LocalizationProvider.getStrings(prefs.language)
        val holidayRepo = HolidayRepository(context)
        val today = CalendarEngine.todayInSriLanka()
        val currentYm = YearMonth.from(today)
        val weekDays = CalendarEngine.orderedDaysOfWeek(prefs.firstDayOfWeek)
        val cells = CalendarEngine.buildMonthGrid(currentYm, prefs.firstDayOfWeek, today)
        val monthHolidays = holidayRepo.holidaysForMonth(currentYm).groupBy { it.date }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(WidgetColors.Surface)
                    .clickable(openAppAction(context, "calendar", today.toString()))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "${strings.monthName(currentYm.monthValue)} ${currentYm.year}",
                        style = TextStyle(
                            color = WidgetColors.Emerald,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    weekDays.forEach { dow ->
                        Text(
                            text = strings.shortDayOfWeek(dow),
                            modifier = GlanceModifier.defaultWeight(),
                            style = TextStyle(
                                color = WidgetColors.TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
                Spacer(modifier = GlanceModifier.height(4.dp))
                cells.chunked(7).forEach { week ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        week.forEach { cell ->
                            val dayHolidays = monthHolidays[cell.date].orEmpty()
                            val isPoya = dayHolidays.any { it.isPoya }
                            val isPublic = dayHolidays.any { it.isPublic }
                            val textColor = when {
                                cell.isToday -> WidgetColors.OnEmerald
                                !cell.isCurrentMonth -> WidgetColors.TextSecondary
                                isPoya -> WidgetColors.Gold
                                isPublic -> WidgetColors.HolidayRed
                                else -> WidgetColors.TextPrimary
                            }
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .cornerRadius(8.dp)
                                    .then(
                                        if (cell.isToday) GlanceModifier.background(WidgetColors.Emerald)
                                        else GlanceModifier
                                    )
                                    .padding(vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cell.date.dayOfMonth.toString(),
                                    style = TextStyle(
                                        color = textColor,
                                        fontSize = 11.sp,
                                        fontWeight = if (cell.isToday || isPoya || isPublic) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class MonthlyCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthlyCalendarWidget()
}
