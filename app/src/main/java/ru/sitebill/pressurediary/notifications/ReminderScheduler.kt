package ru.sitebill.pressurediary.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import ru.sitebill.pressurediary.data.AppSettings
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/** Schedules/cancels the daily measurement-reminder notifications via WorkManager. */
object ReminderScheduler {

    const val CHANNEL_ID = "measurement_reminders"

    const val KEY_PERIOD = "period"
    const val PERIOD_MORNING = "morning"
    const val PERIOD_EVENING = "evening"

    private const val WORK_MORNING = "reminder_morning"
    private const val WORK_EVENING = "reminder_evening"

    fun applySettings(context: Context, settings: AppSettings) {
        if (settings.remindersEnabled) {
            schedule(context, WORK_MORNING, PERIOD_MORNING, settings.morningReminderMinutes, settings.reminderLeadMinutes)
            schedule(context, WORK_EVENING, PERIOD_EVENING, settings.eveningReminderMinutes, settings.reminderLeadMinutes)
        } else {
            cancelAll(context)
        }
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).apply {
            cancelUniqueWork(WORK_MORNING)
            cancelUniqueWork(WORK_EVENING)
        }
    }

    private fun schedule(context: Context, uniqueName: String, period: String, targetMinutes: Int, leadMinutes: Int) {
        val fireMinutes = ((targetMinutes - leadMinutes) % (24 * 60)).let { if (it < 0) it + 24 * 60 else it }
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayFor(fireMinutes).toMinutes(), TimeUnit.MINUTES)
            .setInputData(workDataOf(KEY_PERIOD to period))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(uniqueName, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    private fun initialDelayFor(minutesOfDay: Int): Duration {
        val zone = ZoneId.systemDefault()
        val now = LocalDateTime.now(zone)
        val targetTime = LocalTime.of(minutesOfDay / 60, minutesOfDay % 60)
        var target = LocalDate.now(zone).atTime(targetTime)
        if (!target.isAfter(now)) target = target.plusDays(1)
        return Duration.between(now, target)
    }
}
