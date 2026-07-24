package com.yazan.safetouch.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

const val REMINDER_NOTIFICATION_CHANNEL_ID =
    "safetouch_reminders"

fun createSafeTouchNotificationChannels(
    context: Context
) {
    if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.O
    ) {
        val reminderChannel =
            NotificationChannel(
                REMINDER_NOTIFICATION_CHANNEL_ID,
                "SafeTouch Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Notifications for your scheduled SafeTouch reminders."

                enableVibration(
                    true
                )
            }

        val notificationManager =
            context.getSystemService(
                NotificationManager::class.java
            )

        notificationManager
            .createNotificationChannel(
                reminderChannel
            )
    }
}