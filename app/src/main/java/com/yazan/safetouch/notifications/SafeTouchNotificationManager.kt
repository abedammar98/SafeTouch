package com.yazan.safetouch.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yazan.safetouch.MainActivity
import com.yazan.safetouch.R

private const val TEST_NOTIFICATION_ID =
    1001

private const val REMINDER_NOTIFICATION_ID_OFFSET =
    2000

fun showSafeTouchTestNotification(
    context: Context
): Boolean {
    return showSafeTouchNotification(
        context = context,
        notificationId = TEST_NOTIFICATION_ID,
        reminderId = "notification_test",
        title = "SafeTouch notification test",
        message =
            "Notifications are ready on this device."
    )
}

fun showSafeTouchReminderNotification(
    context: Context,
    reminderId: String,
    reminderTitle: String,
    reminderDescription: String
): Boolean {
    val cleanReminderId =
        reminderId
            .trim()
            .ifBlank {
                "reminder"
            }

    val cleanTitle =
        reminderTitle
            .trim()
            .ifBlank {
                "SafeTouch reminder"
            }

    val cleanDescription =
        reminderDescription
            .trim()
            .ifBlank {
                "It is time for your scheduled reminder."
            }

    val notificationId =
        REMINDER_NOTIFICATION_ID_OFFSET +
                (
                        cleanReminderId.hashCode() and
                                0x0FFFFFFF
                        )

    return showSafeTouchNotification(
        context = context,
        notificationId = notificationId,
        reminderId = cleanReminderId,
        title = cleanTitle,
        message = cleanDescription
    )
}

private fun showSafeTouchNotification(
    context: Context,
    notificationId: Int,
    reminderId: String,
    title: String,
    message: String
): Boolean {
    if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return false
    }

    val notificationManager =
        NotificationManagerCompat.from(
            context
        )

    if (!notificationManager.areNotificationsEnabled()) {
        return false
    }

    val openAppIntent =
        Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP

            putExtra(
                "safetouch_reminder_id",
                reminderId
            )
        }

    val openAppPendingIntent =
        PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

    val notification =
        NotificationCompat.Builder(
            context,
            REMINDER_NOTIFICATION_CHANNEL_ID
        )
            .setSmallIcon(
                R.drawable.ic_safetouch_notification
            )
            .setContentTitle(
                title
            )
            .setContentText(
                message
            )
            .setStyle(
                NotificationCompat
                    .BigTextStyle()
                    .bigText(
                        message
                    )
            )
            .setPriority(
                NotificationCompat.PRIORITY_HIGH
            )
            .setCategory(
                NotificationCompat.CATEGORY_REMINDER
            )
            .setVisibility(
                NotificationCompat.VISIBILITY_PRIVATE
            )
            .setAutoCancel(
                true
            )
            .setContentIntent(
                openAppPendingIntent
            )
            .build()

    return try {
        notificationManager.notify(
            notificationId,
            notification
        )

        true
    } catch (_: SecurityException) {
        false
    }
}