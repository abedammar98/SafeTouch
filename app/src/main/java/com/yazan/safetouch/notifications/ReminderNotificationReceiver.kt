package com.yazan.safetouch.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

const val EXTRA_REMINDER_ID =
    "safetouch_extra_reminder_id"

const val EXTRA_REMINDER_TITLE =
    "safetouch_extra_reminder_title"

const val EXTRA_REMINDER_DESCRIPTION =
    "safetouch_extra_reminder_description"

class ReminderNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        createSafeTouchNotificationChannels(
            context = context
        )

        val reminderId =
            intent.getStringExtra(
                EXTRA_REMINDER_ID
            ).orEmpty()

        val reminderTitle =
            intent.getStringExtra(
                EXTRA_REMINDER_TITLE
            ).orEmpty()

        val reminderDescription =
            intent.getStringExtra(
                EXTRA_REMINDER_DESCRIPTION
            ).orEmpty()

        showSafeTouchReminderNotification(
            context = context,
            reminderId = reminderId,
            reminderTitle = reminderTitle,
            reminderDescription =
                reminderDescription
        )
    }
}