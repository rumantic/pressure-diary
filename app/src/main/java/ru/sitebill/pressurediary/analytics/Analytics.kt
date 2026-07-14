package ru.sitebill.pressurediary.analytics

import android.content.Context
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig

object Analytics {
    private const val API_KEY = "87ae88ea-c0ec-4d67-b6a2-ad83dcdfed53"

    fun init(context: Context) {
        val config = AppMetricaConfig.newConfigBuilder(API_KEY).build()
        AppMetrica.activate(context, config)
    }

    fun trackScreen(screenName: String) {
        AppMetrica.reportEvent("screen_open", mapOf<String, Any>("screen" to screenName))
    }

    fun trackEvent(name: String, attributes: Map<String, Any> = emptyMap()) {
        if (attributes.isEmpty()) {
            AppMetrica.reportEvent(name)
        } else {
            AppMetrica.reportEvent(name, attributes)
        }
    }
}
