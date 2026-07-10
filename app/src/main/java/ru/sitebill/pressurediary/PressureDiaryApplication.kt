package ru.sitebill.pressurediary

import android.app.Application
import ru.sitebill.pressurediary.data.AppContainer
import ru.sitebill.pressurediary.data.DefaultAppContainer

class PressureDiaryApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
