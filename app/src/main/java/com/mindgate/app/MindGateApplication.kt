package com.mindgate.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MindGateApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val nm = getSystemService(NotificationManager::class.java)

        nm.createNotificationChannels(
            listOf(
                NotificationChannel(
                    CHANNEL_MONITOR,
                    "App Monitor",
                    NotificationManager.IMPORTANCE_LOW
                ).apply { setSound(null, null) },

                NotificationChannel(
                    CHANNEL_TIMER,
                    "Focus Timer",
                    NotificationManager.IMPORTANCE_LOW
                ).apply { setSound(null, null) },

                NotificationChannel(
                    CHANNEL_ALERTS,
                    "MindGate Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        )
    }

    companion object {
        const val CHANNEL_MONITOR = "mindgate_monitor"
        const val CHANNEL_TIMER   = "mindgate_timer"
        const val CHANNEL_ALERTS  = "mindgate_alerts"
    }
}
