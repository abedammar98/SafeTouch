package com.yazan.safetouch.notifications

import android.content.Context
import com.yazan.safetouch.model.ReminderDay
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.model.ReminderTime
import com.yazan.safetouch.utils.ReminderOccurrence
import com.yazan.safetouch.utils.findUpcomingReminderOccurrences
import java.util.Calendar
import java.util.Locale

data class ReminderNotificationPlanningResult(
    val scheduledExactlyCount: Int,
    val failedCount: Int,
    val exactAlarmPermissionRequired: Boolean
)

fun scheduleSafeTouchReminderNotifications(
    context: Context,
    reminder: ReminderItem,
    now: Calendar = Calendar.getInstance()
): ReminderNotificationPlanningResult {
    if (
        !reminder.isEnabled ||
        reminder.activeDays.isEmpty() ||
        reminder.scheduledTimes.isEmpty()
    ) {
        return ReminderNotificationPlanningResult(
            scheduledExactlyCount = 0,
            failedCount = 0,
            exactAlarmPermissionRequired = false
        )
    }

    val weeklySlotCount =
        reminder.activeDays.size *
                reminder.scheduledTimes.size

    /*
     * ReminderScheduleUtils checks eight calendar days.
     * Multiplying by two leaves enough room for today's
     * occurrence and the matching weekday next week.
     */
    val upcomingOccurrences =
        findUpcomingReminderOccurrences(
            reminders = listOf(reminder),
            limit = weeklySlotCount * 2,
            now = now
        )

    val nextOccurrenceForEachSlot =
        upcomingOccurrences
            .groupBy { occurrence ->
                buildReminderAlarmSlotKey(
                    occurrence = occurrence
                )
            }
            .mapNotNull { (_, occurrences) ->
                occurrences.minByOrNull { occurrence ->
                    occurrence.occurrenceTimeMillis
                }
            }

    var scheduledExactlyCount = 0
    var failedCount = 0
    var exactAlarmPermissionRequired = false

    nextOccurrenceForEachSlot.forEach { occurrence ->
        val alarmResult =
            scheduleSafeTouchReminderAlarm(
                context = context,
                reminderId = reminder.id,
                reminderTitle = reminder.title,
                reminderDescription =
                    reminder.description,
                occurrenceKey =
                    buildReminderAlarmSlotKey(
                        occurrence = occurrence
                    ),
                triggerAtMillis =
                    occurrence.occurrenceTimeMillis
            )

        when (alarmResult) {
            ReminderAlarmScheduleResult
                .SCHEDULED_EXACTLY -> {
                scheduledExactlyCount++
            }

            ReminderAlarmScheduleResult
                .EXACT_ALARM_PERMISSION_REQUIRED -> {
                exactAlarmPermissionRequired = true
            }

            ReminderAlarmScheduleResult
                .INVALID_TRIGGER_TIME,
            ReminderAlarmScheduleResult
                .SCHEDULING_FAILED -> {
                failedCount++
            }
        }
    }

    return ReminderNotificationPlanningResult(
        scheduledExactlyCount =
            scheduledExactlyCount,
        failedCount = failedCount,
        exactAlarmPermissionRequired =
            exactAlarmPermissionRequired
    )
}

fun scheduleAllSafeTouchReminderNotifications(
    context: Context,
    reminders: List<ReminderItem>,
    now: Calendar = Calendar.getInstance()
): ReminderNotificationPlanningResult {
    var scheduledExactlyCount = 0
    var failedCount = 0
    var exactAlarmPermissionRequired = false

    reminders.forEach { reminder ->
        val result =
            scheduleSafeTouchReminderNotifications(
                context = context,
                reminder = reminder,
                now = now
            )

        scheduledExactlyCount +=
            result.scheduledExactlyCount

        failedCount +=
            result.failedCount

        if (result.exactAlarmPermissionRequired) {
            exactAlarmPermissionRequired = true
        }
    }

    return ReminderNotificationPlanningResult(
        scheduledExactlyCount =
            scheduledExactlyCount,
        failedCount = failedCount,
        exactAlarmPermissionRequired =
            exactAlarmPermissionRequired
    )
}

fun cancelSafeTouchReminderNotifications(
    context: Context,
    reminder: ReminderItem
) {
    reminder.activeDays.forEach { reminderDay ->
        reminder.scheduledTimes.forEach { reminderTime ->
            cancelSafeTouchReminderAlarm(
                context = context,
                reminderId = reminder.id,
                occurrenceKey =
                    buildReminderAlarmSlotKey(
                        reminderDay = reminderDay,
                        reminderTime = reminderTime
                    )
            )
        }
    }
}

private fun buildReminderAlarmSlotKey(
    occurrence: ReminderOccurrence
): String {
    val occurrenceCalendar =
        occurrence.toCalendar()

    val reminderDay =
        calendarDayToReminderDay(
            calendarDay =
                occurrenceCalendar.get(
                    Calendar.DAY_OF_WEEK
                )
        )

    val reminderTime =
        ReminderTime(
            hour =
                occurrenceCalendar.get(
                    Calendar.HOUR_OF_DAY
                ),
            minute =
                occurrenceCalendar.get(
                    Calendar.MINUTE
                )
        )

    return buildReminderAlarmSlotKey(
        reminderDay = reminderDay,
        reminderTime = reminderTime
    )
}

private fun buildReminderAlarmSlotKey(
    reminderDay: ReminderDay,
    reminderTime: ReminderTime
): String {
    return String.format(
        Locale.ENGLISH,
        "%s|%02d:%02d",
        reminderDay.name,
        reminderTime.hour,
        reminderTime.minute
    )
}

private fun calendarDayToReminderDay(
    calendarDay: Int
): ReminderDay {
    return when (calendarDay) {
        Calendar.MONDAY ->
            ReminderDay.MONDAY

        Calendar.TUESDAY ->
            ReminderDay.TUESDAY

        Calendar.WEDNESDAY ->
            ReminderDay.WEDNESDAY

        Calendar.THURSDAY ->
            ReminderDay.THURSDAY

        Calendar.FRIDAY ->
            ReminderDay.FRIDAY

        Calendar.SATURDAY ->
            ReminderDay.SATURDAY

        Calendar.SUNDAY ->
            ReminderDay.SUNDAY

        else -> {
            error(
                "Unsupported Calendar day value: $calendarDay"
            )
        }
    }
}