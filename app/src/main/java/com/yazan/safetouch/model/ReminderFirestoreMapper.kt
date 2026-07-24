package com.yazan.safetouch.model

fun ReminderItem.toFirestoreReminder(): FirestoreReminder {
    return FirestoreReminder(
        id = id,
        badgeText = badgeText,
        title = title,
        schedule = schedule,
        description = description,
        activeDays =
            activeDays.map { reminderDay ->
                reminderDay.name
            },
        scheduledTimes =
            scheduledTimes.map { reminderTime ->
                FirestoreReminderTime(
                    hour = reminderTime.hour,
                    minute = reminderTime.minute
                )
            },
        isEnabled = isEnabled,
        completedOccurrenceKeys =
            completedOccurrenceKeys
    )
}

fun FirestoreReminder.toReminderItemOrNull(): ReminderItem? {
    val cleanId =
        id.trim()

    if (cleanId.isBlank()) {
        return null
    }

    val mappedDays =
        activeDays
            .mapNotNull { dayName ->
                ReminderDay.entries
                    .firstOrNull { reminderDay ->
                        reminderDay.name ==
                                dayName.trim().uppercase()
                    }
            }
            .distinct()

    val mappedTimes =
        scheduledTimes
            .mapNotNull { firestoreTime ->
                if (
                    firestoreTime.hour in 0..23 &&
                    firestoreTime.minute in 0..59
                ) {
                    ReminderTime(
                        hour = firestoreTime.hour,
                        minute = firestoreTime.minute
                    )
                } else {
                    null
                }
            }
            .distinct()

    return ReminderItem(
        id = cleanId,
        badgeText = badgeText,
        title = title,
        schedule = schedule,
        description = description,
        activeDays = mappedDays,
        scheduledTimes = mappedTimes,
        isEnabled = isEnabled,
        completedOccurrenceKeys =
            completedOccurrenceKeys.distinct()
    )
}