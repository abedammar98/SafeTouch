package com.yazan.safetouch.model

import androidx.compose.runtime.Immutable
import java.io.Serializable

enum class ReminderDay(
    val shortLabel: String
) : Serializable {
    MONDAY("Mon"),
    TUESDAY("Tue"),
    WEDNESDAY("Wed"),
    THURSDAY("Thu"),
    FRIDAY("Fri"),
    SATURDAY("Sat"),
    SUNDAY("Sun")
}

@Immutable
data class ReminderTime(
    val hour: Int,
    val minute: Int
) : Serializable {

    init {
        require(hour in 0..23) {
            "Reminder hour must be between 0 and 23."
        }

        require(minute in 0..59) {
            "Reminder minute must be between 0 and 59."
        }
    }
}

@Immutable
data class ReminderItem(
    val id: String,
    val badgeText: String,
    val title: String,
    val schedule: String,
    val description: String,
    val activeDays: List<ReminderDay> =
        ReminderDay.entries.toList(),
    val scheduledTimes: List<ReminderTime> =
        emptyList(),
    val isEnabled: Boolean = true,

    /*
     * Each key identifies one exact completed occurrence.
     *
     * Format:
     * yyyy-MM-dd|HH:mm
     *
     * Example:
     * 2026-07-13|15:00
     */
    val completedOccurrenceKeys: List<String> =
        emptyList()
) : Serializable