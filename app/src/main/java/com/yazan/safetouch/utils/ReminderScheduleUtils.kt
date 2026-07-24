package com.yazan.safetouch.utils

import com.yazan.safetouch.model.ReminderDay
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.model.ReminderTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val OCCURRENCE_KEY_PATTERN =
    "yyyy-MM-dd|HH:mm"

data class ReminderOccurrence(
    val reminder: ReminderItem,
    val occurrenceTimeMillis: Long
) {
    fun toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = occurrenceTimeMillis
        }
    }

    fun buildCompletionKey(): String {
        return buildReminderOccurrenceKey(
            calendar = toCalendar()
        )
    }
}

data class TodayReminderProgress(
    val completedOccurrences: Int,
    val totalOccurrences: Int
)

fun findNextReminderOccurrence(
    reminders: List<ReminderItem>,
    now: Calendar = Calendar.getInstance()
): ReminderOccurrence? {
    return findUpcomingReminderOccurrences(
        reminders = reminders,
        limit = 1,
        now = now
    ).firstOrNull()
}

fun findUpcomingReminderOccurrences(
    reminders: List<ReminderItem>,
    limit: Int,
    now: Calendar = Calendar.getInstance()
): List<ReminderOccurrence> {
    if (limit <= 0) {
        return emptyList()
    }

    val upcomingOccurrences =
        mutableListOf<ReminderOccurrence>()

    reminders
        .filter(::canGenerateTimedOccurrences)
        .forEach { reminder ->
            /*
             * Eight calendar days are checked so a reminder can
             * still be found on the same weekday next week when
             * today's scheduled time has already passed.
             */
            for (dayOffset in 0..7) {
                val candidateDay =
                    now.clone() as Calendar

                candidateDay.add(
                    Calendar.DAY_OF_YEAR,
                    dayOffset
                )

                if (
                    !isReminderActiveOnDate(
                        reminder = reminder,
                        date = candidateDay
                    )
                ) {
                    continue
                }

                reminder.scheduledTimes.forEach { reminderTime ->
                    val candidateTime =
                        buildOccurrenceCalendar(
                            date = candidateDay,
                            reminderTime = reminderTime
                        )

                    if (
                        candidateTime.after(now) &&
                        !isReminderOccurrenceCompleted(
                            reminder = reminder,
                            occurrenceCalendar =
                                candidateTime,
                            now = now
                        )
                    ) {
                        upcomingOccurrences +=
                            ReminderOccurrence(
                                reminder = reminder,
                                occurrenceTimeMillis =
                                    candidateTime.timeInMillis
                            )
                    }
                }
            }
        }

    return upcomingOccurrences
        .sortedBy { occurrence ->
            occurrence.occurrenceTimeMillis
        }
        .take(limit)
}

fun findReminderOccurrencesForDate(
    reminders: List<ReminderItem>,
    date: Calendar
): List<ReminderOccurrence> {
    return reminders
        .filter(::canGenerateTimedOccurrences)
        .filter { reminder ->
            isReminderActiveOnDate(
                reminder = reminder,
                date = date
            )
        }
        .flatMap { reminder ->
            reminder.scheduledTimes.map { reminderTime ->
                val occurrenceCalendar =
                    buildOccurrenceCalendar(
                        date = date,
                        reminderTime = reminderTime
                    )

                ReminderOccurrence(
                    reminder = reminder,
                    occurrenceTimeMillis =
                        occurrenceCalendar.timeInMillis
                )
            }
        }
        .sortedBy { occurrence ->
            occurrence.occurrenceTimeMillis
        }
}

fun calculateTodayReminderProgress(
    reminders: List<ReminderItem>,
    now: Calendar = Calendar.getInstance()
): TodayReminderProgress {
    val todayOccurrences =
        findReminderOccurrencesForDate(
            reminders = reminders,
            date = now
        )

    val completedCount =
        todayOccurrences.count { occurrence ->
            isReminderOccurrenceCompleted(
                reminder = occurrence.reminder,
                occurrenceCalendar =
                    occurrence.toCalendar(),
                now = now
            )
        }

    return TodayReminderProgress(
        completedOccurrences = completedCount,
        totalOccurrences = todayOccurrences.size
    )
}

fun buildReminderOccurrenceKey(
    calendar: Calendar
): String {
    val formatter = SimpleDateFormat(
        OCCURRENCE_KEY_PATTERN,
        Locale.ENGLISH
    ).apply {
        timeZone = calendar.timeZone
    }

    return formatter.format(
        calendar.time
    )
}

@Suppress("UNUSED_PARAMETER")
fun isReminderOccurrenceCompleted(
    reminder: ReminderItem,
    occurrenceCalendar: Calendar,
    now: Calendar = Calendar.getInstance()
): Boolean {
    val occurrenceKey =
        buildReminderOccurrenceKey(
            calendar = occurrenceCalendar
        )

    return occurrenceKey in
            reminder.completedOccurrenceKeys
}

fun formatOccurrenceTime(
    occurrence: ReminderOccurrence
): String {
    val occurrenceCalendar =
        occurrence.toCalendar()

    val formatter = SimpleDateFormat(
        "h:mm a",
        Locale.ENGLISH
    ).apply {
        timeZone = occurrenceCalendar.timeZone
    }

    return formatter.format(
        occurrenceCalendar.time
    )
}

fun formatOccurrenceLabel(
    occurrence: ReminderOccurrence,
    now: Calendar = Calendar.getInstance()
): String {
    val occurrenceCalendar =
        occurrence.toCalendar()

    val timeText = formatOccurrenceTime(
        occurrence = occurrence
    )

    return when {
        isSameCalendarDate(
            first = occurrenceCalendar,
            second = now
        ) -> {
            timeText
        }

        isTomorrow(
            candidate = occurrenceCalendar,
            now = now
        ) -> {
            "Tomorrow\n$timeText"
        }

        else -> {
            val formatter = SimpleDateFormat(
                "EEE",
                Locale.ENGLISH
            ).apply {
                timeZone =
                    occurrenceCalendar.timeZone
            }

            val dayText = formatter.format(
                occurrenceCalendar.time
            )

            "$dayText\n$timeText"
        }
    }
}

private fun canGenerateTimedOccurrences(
    reminder: ReminderItem
): Boolean {
    return reminder.isEnabled &&
            reminder.activeDays.isNotEmpty() &&
            reminder.scheduledTimes.isNotEmpty()
}

private fun isReminderActiveOnDate(
    reminder: ReminderItem,
    date: Calendar
): Boolean {
    val reminderDay =
        calendarDayToReminderDay(
            calendarDay = date.get(
                Calendar.DAY_OF_WEEK
            )
        )

    return reminderDay in reminder.activeDays
}

private fun buildOccurrenceCalendar(
    date: Calendar,
    reminderTime: ReminderTime
): Calendar {
    return (date.clone() as Calendar).apply {
        set(
            Calendar.HOUR_OF_DAY,
            reminderTime.hour
        )

        set(
            Calendar.MINUTE,
            reminderTime.minute
        )

        set(
            Calendar.SECOND,
            0
        )

        set(
            Calendar.MILLISECOND,
            0
        )
    }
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

private fun isTomorrow(
    candidate: Calendar,
    now: Calendar
): Boolean {
    val tomorrow =
        now.clone() as Calendar

    tomorrow.add(
        Calendar.DAY_OF_YEAR,
        1
    )

    return isSameCalendarDate(
        first = candidate,
        second = tomorrow
    )
}

private fun isSameCalendarDate(
    first: Calendar,
    second: Calendar
): Boolean {
    return first.get(Calendar.ERA) ==
            second.get(Calendar.ERA) &&
            first.get(Calendar.YEAR) ==
            second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) ==
            second.get(Calendar.DAY_OF_YEAR)
}