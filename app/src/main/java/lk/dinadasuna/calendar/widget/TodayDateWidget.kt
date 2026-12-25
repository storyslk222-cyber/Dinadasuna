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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.localization.LocalizationProvider

class TodayDateWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val strings = LocalizationProvider.getStrings(prefs.language)
        val holidays = HolidayRepository(context)
        val today = CalendarEngine.todayInSriLanka()
        val todayHoliday = holidays.holidaysForDate(today).firstOrNull()

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(WidgetColors.Surface)
                    .clickable(openAppAction(context, "calendar", today.toString()))
                    .padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Horizontal.Start,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = strings.appName,
                        style = TextStyle(
                            color = WidgetColors.Emerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = today.dayOfMonth.toString(),
                    style = TextStyle(
                        color = WidgetColors.TextPrimary,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${strings.monthName(today.monthValue)} ${today.year}",
                    style = TextStyle(
                        color = WidgetColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = strings.fullDayOfWeek(today.dayOfWeek),
                    style = TextStyle(
                        color = WidgetColors.TextSecondary,
                        fontSize = 12.sp
                    )
                )
                if (todayHoliday != null) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = todayHoliday.localizedName(prefs.language),
                        maxLines = 1,
                        style = TextStyle(
                            color = if (todayHoliday.isPoya) WidgetColors.Gold else WidgetColors.HolidayRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

class TodayDateWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayDateWidget()
}
