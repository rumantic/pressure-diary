package ru.sitebill.pressurediary.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import ru.sitebill.pressurediary.MainActivity
import ru.sitebill.pressurediary.PressureDiaryApplication
import ru.sitebill.pressurediary.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Fires once per day for the morning/evening period; skips the notification if that period is already logged. */
class ReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as PressureDiaryApplication).container
        val settings = container.settingsRepository.settings.first()
        if (!settings.remindersEnabled) return Result.success()

        val period = inputData.getString(ReminderScheduler.KEY_PERIOD) ?: return Result.success()
        val zone = ZoneId.systemDefault()
        val todayStart = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
        val todayEntries = container.measurementRepository.observeSince(todayStart).first()

        val alreadyLogged = todayEntries.any { entry ->
            val minuteOfDay = Instant.ofEpochMilli(entry.timestampMillis).atZone(zone).toLocalTime()
                .let { it.hour * 60 + it.minute }
            when (period) {
                ReminderScheduler.PERIOD_MORNING -> minuteOfDay in settings.morningReminderMinutes until settings.eveningReminderMinutes
                ReminderScheduler.PERIOD_EVENING -> minuteOfDay >= settings.eveningReminderMinutes
                else -> false
            }
        }
        if (!alreadyLogged) postNotification(period)
        return Result.success()
    }

    private fun postNotification(period: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val text = if (period == ReminderScheduler.PERIOD_MORNING) {
            "Не забудьте про утреннее измерение"
        } else {
            "Не забудьте про вечернее измерение"
        }

        val contentIntent = Intent(applicationContext, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Пора измерить давление")
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val notificationId = if (period == ReminderScheduler.PERIOD_MORNING) 1001 else 1002
        NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
    }
}
