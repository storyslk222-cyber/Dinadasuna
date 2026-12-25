package lk.dinadasuna.calendar.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceModifier
import androidx.glance.action.Action
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.updateAll
import androidx.glance.color.ColorProvider
import lk.dinadasuna.calendar.MainActivity

object WidgetExtras {
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_TARGET_DATE = "extra_target_date"
}

object WidgetColors {
    val Surface = ColorProvider(
        day = Color(0xFFFAF6EE),
        night = Color(0xFF131D1A)
    )
    val CardContainer = ColorProvider(
        day = Color(0xFFF1EAE0),
        night = Color(0xFF1B2925)
    )
    val Emerald = ColorProvider(
        day = Color(0xFF0B6B4F),
        night = Color(0xFF52C99E)
    )
    val Gold = ColorProvider(
        day = Color(0xFFB5801E),
        night = Color(0xFFEAC066)
    )
    val HolidayRed = ColorProvider(
        day = Color(0xFFC62828),
        night = Color(0xFFEF9A9A)
    )
    val TextPrimary = ColorProvider(
        day = Color(0xFF16241F),
        night = Color(0xFFF3EFE6)
    )
    val TextSecondary = ColorProvider(
        day = Color(0xFF4F625B),
        night = Color(0xFFB4C4BE)
    )
    val OnEmerald = ColorProvider(
        day = Color(0xFFFFFFFF),
        night = Color(0xFF072118)
    )
}

fun openAppAction(context: Context, tabRoute: String, targetDate: String? = null): Action {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(WidgetExtras.EXTRA_OPEN_TAB, tabRoute)
        if (targetDate != null) {
            putExtra(WidgetExtras.EXTRA_TARGET_DATE, targetDate)
        }
    }
    return actionStartActivity(intent)
}

object WidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        runCatching { TodayDateWidget().updateAll(appContext) }
        runCatching { MonthlyCalendarWidget().updateAll(appContext) }
        runCatching { UpcomingEventsWidget().updateAll(appContext) }
        runCatching { NextPoyaWidget().updateAll(appContext) }
        runCatching { NextHolidayWidget().updateAll(appContext) }
    }
}
