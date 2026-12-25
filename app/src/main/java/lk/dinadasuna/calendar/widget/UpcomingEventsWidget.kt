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
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import lk.dinadasuna.calendar.data.local.DinadasunaDatabase
import lk.dinadasuna.calendar.data.local.PreferencesRepository
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.domain.RecurrenceEngine
import lk.dinadasuna.calendar.localization.LocalizationProvider

class UpcomingEventsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val strings = LocalizationProvider.getStrings(prefs.language)
        val db = DinadasunaDatabase.getInstance(context)
        val today = CalendarEngine.todayInSriLanka()
        val events = db.eventDao().getAllEventsOnce()
        val upcoming = RecurrenceEngine.expandEventsInRange(events, today, today.plusDays(60)).take(3)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(WidgetColors.Surface)
                    .clickable(openAppAction(context, "events"))
                    .padding(14.dp)
            ) {
                Text(
                    text = strings.navEvents,
                    style = TextStyle(
                        color = WidgetColors.Emerald,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
                if (upcoming.isEmpty()) {
                    Text(
                        text = strings.noUpcomingEvents,
                        style = TextStyle(
                            color = WidgetColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    )
                } else {
                    upcoming.forEach { occ ->
                        Column(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .cornerRadius(10.dp)
                                .background(WidgetColors.CardContainer)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = occ.event.title,
                                maxLines = 1,
                                style = TextStyle(
                                    color = WidgetColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = strings.formatDateShort(occ.occurrenceDate),
                                style = TextStyle(
                                    color = WidgetColors.TextSecondary,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

class UpcomingEventsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = UpcomingEventsWidget()
}
