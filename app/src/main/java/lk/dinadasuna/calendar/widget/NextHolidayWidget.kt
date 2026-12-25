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
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.localization.LocalizationProvider
import java.time.temporal.ChronoUnit

class NextHolidayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val strings = LocalizationProvider.getStrings(prefs.language)
        val today = CalendarEngine.todayInSriLanka()
        val nextHoliday = HolidayRepository(context).nextPublicHolidayOnOrAfter(today)
        val daysLeft = nextHoliday?.let { ChronoUnit.DAYS.between(today, it.date) }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(WidgetColors.Surface)
                    .clickable(openAppAction(context, "holidays", nextHoliday?.date?.toString()))
                    .padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = strings.nextHolidayTitle,
                    style = TextStyle(
                        color = WidgetColors.HolidayRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
                if (nextHoliday != null) {
                    Text(
                        text = nextHoliday.localizedName(prefs.language),
                        maxLines = 2,
                        style = TextStyle(
                            color = WidgetColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = strings.formatDateShort(nextHoliday.date),
                        style = TextStyle(
                            color = WidgetColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    )
                    daysLeft?.let { d ->
                        val countdown = when (d) {
                            0L -> strings.todayTag
                            1L -> strings.tomorrowTag
                            else -> strings.inDays(d)
                        }
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = countdown,
                            style = TextStyle(
                                color = WidgetColors.Emerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                } else {
                    Text(
                        text = strings.unverifiedYearNotice(today.year),
                        style = TextStyle(color = WidgetColors.TextSecondary, fontSize = 11.sp)
                    )
                }
            }
        }
    }
}

class NextHolidayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NextHolidayWidget()
}
