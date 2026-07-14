package ru.sitebill.pressurediary

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.data.AppContainer
import ru.sitebill.pressurediary.data.DefaultAppContainer
import ru.sitebill.pressurediary.notifications.ReminderScheduler

class PressureDiaryApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        Analytics.init(this)
        container = DefaultAppContainer(this)
        createReminderNotificationChannel()
    }

    private fun createReminderNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            ReminderScheduler.CHANNEL_ID,
            "Напоминания об измерении",
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
