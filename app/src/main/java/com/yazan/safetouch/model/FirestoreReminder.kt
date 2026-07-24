package com.yazan.safetouch.model

data class FirestoreReminderTime(
    val hour: Int = 0,
    val minute: Int = 0
)

data class FirestoreReminder(
    val id: String = "",
    val badgeText: String = "",
    val title: String = "",
    val schedule: String = "",
    val description: String = "",
    val activeDays: List<String> = emptyList(),
    val scheduledTimes: List<FirestoreReminderTime> = emptyList(),
    val isEnabled: Boolean = true,
    val completedOccurrenceKeys: List<String> = emptyList()
)