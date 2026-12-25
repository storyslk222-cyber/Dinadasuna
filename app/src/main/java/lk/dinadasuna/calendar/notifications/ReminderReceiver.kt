package lk.dinadasuna.calendar.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import lk.dinadasuna.calendar.MainActivity
import lk.dinadasuna.calendar.R

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationChannels.ensureCreated(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val title = intent.getStringExtra(ReminderExtras.EXTRA_TITLE) ?: "දිනදසුන"
        val body = intent.getStringExtra(ReminderExtras.EXTRA_BODY) ?: ""
        val channelId = intent.getStringExtra(ReminderExtras.EXTRA_CHANNEL)
            ?: NotificationChannels.CHANNEL_EVENTS
        val notifId = intent.getIntExtra(ReminderExtras.EXTRA_NOTIFICATION_ID, 1001)
        val targetDate = intent.getStringExtra(ReminderExtras.EXTRA_TARGET_DATE)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (targetDate != null) {
                putExtra(ReminderExtras.EXTRA_TARGET_DATE, targetDate)
            }
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_calendar)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime; fail safely.
        }
    }
}
