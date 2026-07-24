package com.yazan.safetouch.notifications

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

const val EXTRA_REMINDER_OCCURRENCE_KEY =
    "safetouch_extra_reminder_occurrence_key"

enum class ReminderAlarmScheduleResult {
    SCHEDULED_EXACTLY,
    EXACT_ALARM_PERMISSION_REQUIRED,
    INVALID_TRIGGER_TIME,
    SCHEDULING_FAILED
}

@SuppressLint("ScheduleExactAlarm")
fun scheduleSafeTouchReminderAlarm(
    context: Context,
    reminderId: String,
    reminderTitle: String,
    reminderDescription: String,
    occurrenceKey: String,
    triggerAtMillis: Long
): ReminderAlarmScheduleResult {
    if (
        reminderId.isBlank() ||
        occurrenceKey.isBlank() ||
        triggerAtMillis <= System.currentTimeMillis()
    ) {
        return ReminderAlarmScheduleResult.INVALID_TRIGGER_TIME
    }

    val alarmManager =
        context.getSystemService(
            AlarmManager::class.java
        ) ?: return ReminderAlarmScheduleResult.SCHEDULING_FAILED

    if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.S &&
        !alarmManager.canScheduleExactAlarms()
    ) {
        return ReminderAlarmScheduleResult
            .EXACT_ALARM_PERMISSION_REQUIRED
    }

    val reminderPendingIntent =
        buildReminderAlarmPendingIntent(
            context = context,
            reminderId = reminderId,
            reminderTitle = reminderTitle,
            reminderDescription =
                reminderDescription,
            occurrenceKey = occurrenceKey,
            pendingIntentFlags =
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
        ) ?: return ReminderAlarmScheduleResult.SCHEDULING_FAILED

    return try {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            reminderPendingIntent
        )

        ReminderAlarmScheduleResult.SCHEDULED_EXACTLY
    } catch (_: SecurityException) {
        ReminderAlarmScheduleResult
            .EXACT_ALARM_PERMISSION_REQUIRED
    } catch (_: Exception) {
        ReminderAlarmScheduleResult.SCHEDULING_FAILED
    }
}

fun cancelSafeTouchReminderAlarm(
    context: Context,
    reminderId: String,
    occurrenceKey: String
) {
    if (
        reminderId.isBlank() ||
        occurrenceKey.isBlank()
    ) {
        return
    }

    val alarmManager =
        context.getSystemService(
            AlarmManager::class.java
        ) ?: return

    val reminderPendingIntent =
        buildReminderAlarmPendingIntent(
            context = context,
            reminderId = reminderId,
            reminderTitle = "",
            reminderDescription = "",
            occurrenceKey = occurrenceKey,
            pendingIntentFlags =
                PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE
        )

    if (reminderPendingIntent != null) {
        alarmManager.cancel(
            reminderPendingIntent
        )

        reminderPendingIntent.cancel()
    }
}

fun canScheduleExactSafeTouchAlarms(
    context: Context
): Boolean {
    if (
        Build.VERSION.SDK_INT <
        Build.VERSION_CODES.S
    ) {
        return true
    }

    val alarmManager =
        context.getSystemService(
            AlarmManager::class.java
        ) ?: return false

    return alarmManager.canScheduleExactAlarms()
}

private fun buildReminderAlarmPendingIntent(
    context: Context,
    reminderId: String,
    reminderTitle: String,
    reminderDescription: String,
    occurrenceKey: String,
    pendingIntentFlags: Int
): PendingIntent? {
    val applicationContext =
        context.applicationContext

    val alarmIntent =
        Intent(
            applicationContext,
            ReminderNotificationReceiver::class.java
        ).apply {
            putExtra(
                EXTRA_REMINDER_ID,
                reminderId
            )

            putExtra(
                EXTRA_REMINDER_TITLE,
                reminderTitle
            )

            putExtra(
                EXTRA_REMINDER_DESCRIPTION,
                reminderDescription
            )

            putExtra(
                EXTRA_REMINDER_OCCURRENCE_KEY,
                occurrenceKey
            )
        }

    return PendingIntent.getBroadcast(
        applicationContext,
        buildReminderAlarmRequestCode(
            reminderId = reminderId,
            occurrenceKey = occurrenceKey
        ),
        alarmIntent,
        pendingIntentFlags
    )
}

private fun buildReminderAlarmRequestCode(
    reminderId: String,
    occurrenceKey: String
): Int {
    return "$reminderId|$occurrenceKey"
        .hashCode() and
            Int.MAX_VALUE
}