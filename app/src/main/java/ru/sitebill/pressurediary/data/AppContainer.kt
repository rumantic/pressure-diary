package ru.sitebill.pressurediary.data

import android.content.Context

/** Simple manual service locator — no DI framework needed at this app's size. */
interface AppContainer {
    val appContext: Context
    val measurementRepository: MeasurementRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val appContext: Context = context.applicationContext
    override val measurementRepository: MeasurementRepository by lazy {
        MeasurementRepository(AppDatabase.getInstance(context).measurementDao())
    }
    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(context)
    }
}
