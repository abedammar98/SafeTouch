package com.yazan.safetouch.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yazan.safetouch.data.deleteReminderFromFirestore
import com.yazan.safetouch.data.loadRemindersFromFirestore
import com.yazan.safetouch.data.saveReminderToFirestore
import com.yazan.safetouch.model.ReminderDay
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.model.ReminderTime
import com.yazan.safetouch.model.toFirestoreReminder
import com.yazan.safetouch.navigation.DashboardTab
import com.yazan.safetouch.notifications.cancelSafeTouchReminderNotifications
import com.yazan.safetouch.notifications.scheduleAllSafeTouchReminderNotifications
import com.yazan.safetouch.ui.components.SafeTouchBackground
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.utils.buildReminderOccurrenceKey
import com.yazan.safetouch.utils.findNextReminderOccurrence
import java.util.Calendar
import java.util.Locale

private const val SHOWER_SUGGESTION_REMINDER_ID =
    "shower_suggestion"

private const val CUSTOM_REMINDER_ID_PREFIX =
    "custom_reminder_"

private const val REMINDER_SYNC_LOG_TAG =
    "SafeTouchReminders"

private const val REMINDERS_INITIALIZED_FIELD =
    "remindersInitialized"

@Composable
fun DashboardScreen(
    isGuest: Boolean = true,
    displayName: String? = null,
    email: String? = null,
    providerName: String? = null,
    accountStatus: String? = null,
    onSignOut: () -> Unit = {}
) {
    val firebaseAuth = remember {
        FirebaseAuth.getInstance()
    }

    val firebaseFirestore = remember {
        FirebaseFirestore.getInstance()
    }

    val context =
        LocalContext.current

    val signedInUserId =
        if (isGuest) {
            null
        } else {
            firebaseAuth.currentUser?.uid
        }

    var selectedTab by rememberSaveable {
        mutableStateOf(DashboardTab.HOME)
    }

    var showAddReminderForm by rememberSaveable {
        mutableStateOf(false)
    }

    var showEditReminderForm by rememberSaveable {
        mutableStateOf(false)
    }

    var selectedReminderId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var reminders by remember {
        mutableStateOf(createInitialReminders())
    }

    var remindersReadyForScheduling by remember(
        isGuest,
        signedInUserId
    ) {
        mutableStateOf(
            isGuest ||
                    signedInUserId.isNullOrBlank()
        )
    }

    fun saveReminderForCurrentUser(
        reminder: ReminderItem
    ) {
        val userId =
            signedInUserId
                ?.takeIf { it.isNotBlank() }
                ?: return

        saveReminderToFirestore(
            firebaseFirestore =
                firebaseFirestore,
            userId = userId,
            reminder = reminder
        )
    }

    fun deleteReminderForCurrentUser(
        reminderId: String
    ) {
        val userId =
            signedInUserId
                ?.takeIf { it.isNotBlank() }
                ?: return

        deleteReminderFromFirestore(
            firebaseFirestore =
                firebaseFirestore,
            userId = userId,
            reminderId = reminderId
        )
    }

    LaunchedEffect(
        isGuest,
        signedInUserId
    ) {
        if (
            isGuest ||
            signedInUserId.isNullOrBlank()
        ) {
            return@LaunchedEffect
        }

        val userId =
            signedInUserId

        val userDocument =
            firebaseFirestore
                .collection("users")
                .document(userId)

        userDocument
            .get()
            .addOnSuccessListener { documentSnapshot ->
                val remindersInitialized =
                    documentSnapshot.getBoolean(
                        REMINDERS_INITIALIZED_FIELD
                    ) == true

                if (remindersInitialized) {
                    loadRemindersFromFirestore(
                        firebaseFirestore =
                            firebaseFirestore,
                        userId = userId,
                        onSuccess = { cloudReminders ->
                            reminders =
                                cloudReminders

                            remindersReadyForScheduling =
                                true
                        }
                    )
                } else {
                    val starterReminders =
                        createInitialReminders()

                    val writeBatch =
                        firebaseFirestore.batch()

                    starterReminders.forEach { reminder ->
                        val reminderDocument =
                            userDocument
                                .collection(
                                    "reminders"
                                )
                                .document(
                                    reminder.id
                                )

                        writeBatch.set(
                            reminderDocument,
                            reminder
                                .toFirestoreReminder()
                        )
                    }

                    writeBatch.set(
                        userDocument,
                        mapOf(
                            REMINDERS_INITIALIZED_FIELD to
                                    true
                        ),
                        SetOptions.merge()
                    )

                    writeBatch
                        .commit()
                        .addOnSuccessListener {
                            reminders =
                                starterReminders

                            remindersReadyForScheduling =
                                true
                        }
                        .addOnFailureListener { exception ->
                            remindersReadyForScheduling =
                                true

                            Log.e(
                                REMINDER_SYNC_LOG_TAG,
                                "Failed to initialize cloud reminders.",
                                exception
                            )
                        }
                }
            }
            .addOnFailureListener { exception ->
                remindersReadyForScheduling =
                    true

                Log.e(
                    REMINDER_SYNC_LOG_TAG,
                    "Failed to check reminder initialization state.",
                    exception
                )
            }
    }

    LaunchedEffect(
        remindersReadyForScheduling,
        reminders
    ) {
        if (!remindersReadyForScheduling) {
            return@LaunchedEffect
        }

        val planningResult =
            scheduleAllSafeTouchReminderNotifications(
                context =
                    context.applicationContext,
                reminders =
                    reminders
            )

        if (
            planningResult
                .exactAlarmPermissionRequired
        ) {
            Log.w(
                REMINDER_SYNC_LOG_TAG,
                "Exact-alarm access is required before reminder notifications can be scheduled."
            )
        }

        if (planningResult.failedCount > 0) {
            Log.w(
                REMINDER_SYNC_LOG_TAG,
                "Failed to schedule ${planningResult.failedCount} reminder notification alarms."
            )
        }
    }

    val selectedReminder =
        reminders.firstOrNull { reminder ->
            reminder.id ==
                    selectedReminderId
        }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            DashboardBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    showAddReminderForm = false
                    showEditReminderForm = false
                    selectedReminderId = null
                }
            )
        }
    ) { innerPadding ->
        SafeTouchBackground {
            when (selectedTab) {
                DashboardTab.HOME -> {
                    HomeDashboardContent(
                        reminders = reminders,
                        onAddReminder = {
                            selectedTab =
                                DashboardTab.REMINDERS

                            selectedReminderId =
                                null

                            showEditReminderForm =
                                false

                            showAddReminderForm =
                                true
                        },
                        onViewSchedule = {
                            selectedTab =
                                DashboardTab.REMINDERS

                            selectedReminderId =
                                null

                            showAddReminderForm =
                                false

                            showEditReminderForm =
                                false
                        },
                        onMarkReminderCompleted = { reminderId ->
                            val reminderToComplete =
                                reminders
                                    .firstOrNull { reminder ->
                                        reminder.id ==
                                                reminderId
                                    }

                            val occurrenceToComplete =
                                reminderToComplete
                                    ?.let { reminder ->
                                        findNextReminderOccurrence(
                                            reminders =
                                                listOf(
                                                    reminder
                                                ),
                                            now =
                                                Calendar
                                                    .getInstance()
                                        )
                                    }

                            if (
                                reminderToComplete != null &&
                                occurrenceToComplete != null
                            ) {
                                cancelSafeTouchReminderNotifications(
                                    context =
                                        context.applicationContext,
                                    reminder =
                                        reminderToComplete
                                )

                                val occurrenceKey =
                                    occurrenceToComplete
                                        .buildCompletionKey()

                                val updatedReminder =
                                    reminderToComplete.copy(
                                        completedOccurrenceKeys =
                                            (
                                                    reminderToComplete
                                                        .completedOccurrenceKeys +
                                                            occurrenceKey
                                                    )
                                                .distinct()
                                    )

                                reminders =
                                    reminders.map { reminder ->
                                        if (
                                            reminder.id ==
                                            reminderId
                                        ) {
                                            updatedReminder
                                        } else {
                                            reminder
                                        }
                                    }

                                saveReminderForCurrentUser(
                                    updatedReminder
                                )
                            }
                        },
                        onUseSuggestion = {
                            val suggestionAlreadyExists =
                                reminders.any { reminder ->
                                    reminder.id ==
                                            SHOWER_SUGGESTION_REMINDER_ID
                                }

                            if (!suggestionAlreadyExists) {
                                val newReminder =
                                    ReminderItem(
                                        id =
                                            SHOWER_SUGGESTION_REMINDER_ID,
                                        badgeText =
                                            "S",
                                        title =
                                            "Evening shower",
                                        schedule =
                                            "Every day • 7:30 PM",
                                        description =
                                            "Take a relaxing shower during your evening routine.",
                                        activeDays =
                                            allReminderDays(),
                                        scheduledTimes =
                                            listOf(
                                                ReminderTime(
                                                    hour = 19,
                                                    minute = 30
                                                )
                                            ),
                                        isEnabled =
                                            true
                                    )

                                reminders =
                                    reminders +
                                            newReminder

                                saveReminderForCurrentUser(
                                    newReminder
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                DashboardTab.REMINDERS -> {
                    when {
                        showEditReminderForm &&
                                selectedReminder != null -> {

                            AddReminderScreen(
                                initialReminder =
                                    selectedReminder,
                                onBack = {
                                    showEditReminderForm =
                                        false
                                },
                                onSaveReminder = {
                                        title,
                                        selectedDays,
                                        hour,
                                        minute ->

                                    val updatedDays =
                                        selectedDays
                                            .mapNotNull { day ->
                                                reminderDayFromLabel(
                                                    day
                                                )
                                            }

                                    val updatedTime =
                                        ReminderTime(
                                            hour =
                                                hour,
                                            minute =
                                                minute
                                        )

                                    val updatedTimes =
                                        buildUpdatedReminderTimes(
                                            currentTimes =
                                                selectedReminder
                                                    .scheduledTimes,
                                            updatedFirstTime =
                                                updatedTime
                                        )

                                    cancelSafeTouchReminderNotifications(
                                        context =
                                            context.applicationContext,
                                        reminder =
                                            selectedReminder
                                    )

                                    val updatedReminder =
                                        selectedReminder.copy(
                                            badgeText =
                                                buildReminderBadge(
                                                    title
                                                ),
                                            title =
                                                title,
                                            schedule =
                                                buildReminderSchedule(
                                                    selectedDays =
                                                        selectedDays,
                                                    scheduledTimes =
                                                        updatedTimes
                                                ),
                                            activeDays =
                                                updatedDays,
                                            scheduledTimes =
                                                updatedTimes
                                        )

                                    reminders =
                                        reminders.map { reminder ->
                                            if (
                                                reminder.id ==
                                                selectedReminder.id
                                            ) {
                                                updatedReminder
                                            } else {
                                                reminder
                                            }
                                        }

                                    saveReminderForCurrentUser(
                                        updatedReminder
                                    )

                                    showEditReminderForm =
                                        false
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }

                        selectedReminder != null -> {
                            ReminderDetailsScreen(
                                reminder =
                                    selectedReminder,
                                onBack = {
                                    selectedReminderId =
                                        null

                                    showEditReminderForm =
                                        false
                                },
                                onEdit = {
                                    showEditReminderForm =
                                        true
                                },
                                onDeleteConfirmed = {
                                    val deletedReminderId =
                                        selectedReminder.id

                                    cancelSafeTouchReminderNotifications(
                                        context =
                                            context.applicationContext,
                                        reminder =
                                            selectedReminder
                                    )

                                    reminders =
                                        reminders.filterNot { reminder ->
                                            reminder.id ==
                                                    deletedReminderId
                                        }

                                    deleteReminderForCurrentUser(
                                        deletedReminderId
                                    )

                                    selectedReminderId =
                                        null

                                    showEditReminderForm =
                                        false
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }

                        showAddReminderForm -> {
                            AddReminderScreen(
                                onBack = {
                                    showAddReminderForm =
                                        false
                                },
                                onSaveReminder = {
                                        title,
                                        selectedDays,
                                        hour,
                                        minute ->

                                    val newReminderId =
                                        generateNextCustomReminderId(
                                            reminders
                                        )

                                    val scheduledTimes =
                                        listOf(
                                            ReminderTime(
                                                hour =
                                                    hour,
                                                minute =
                                                    minute
                                            )
                                        )

                                    val newReminder =
                                        ReminderItem(
                                            id =
                                                newReminderId,
                                            badgeText =
                                                buildReminderBadge(
                                                    title
                                                ),
                                            title =
                                                title,
                                            schedule =
                                                buildReminderSchedule(
                                                    selectedDays =
                                                        selectedDays,
                                                    scheduledTimes =
                                                        scheduledTimes
                                                ),
                                            description =
                                                "A personal reminder created for your routine.",
                                            activeDays =
                                                selectedDays
                                                    .mapNotNull { day ->
                                                        reminderDayFromLabel(
                                                            day
                                                        )
                                                    },
                                            scheduledTimes =
                                                scheduledTimes,
                                            isEnabled =
                                                true
                                        )

                                    reminders =
                                        reminders +
                                                newReminder

                                    saveReminderForCurrentUser(
                                        newReminder
                                    )

                                    showAddReminderForm =
                                        false
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }

                        else -> {
                            RemindersScreen(
                                reminders =
                                    reminders,
                                onReminderEnabledChange = {
                                        reminderId,
                                        enabled ->

                                    val reminderToUpdate =
                                        reminders
                                            .firstOrNull { reminder ->
                                                reminder.id ==
                                                        reminderId
                                            }

                                    if (
                                        reminderToUpdate != null
                                    ) {
                                        if (!enabled) {
                                            cancelSafeTouchReminderNotifications(
                                                context =
                                                    context.applicationContext,
                                                reminder =
                                                    reminderToUpdate
                                            )
                                        }

                                        val updatedReminder =
                                            reminderToUpdate.copy(
                                                isEnabled =
                                                    enabled
                                            )

                                        reminders =
                                            reminders.map { reminder ->
                                                if (
                                                    reminder.id ==
                                                    reminderId
                                                ) {
                                                    updatedReminder
                                                } else {
                                                    reminder
                                                }
                                            }

                                        saveReminderForCurrentUser(
                                            updatedReminder
                                        )
                                    }
                                },
                                onReminderSelected = { reminderId ->
                                    showAddReminderForm =
                                        false

                                    showEditReminderForm =
                                        false

                                    selectedReminderId =
                                        reminderId
                                },
                                onAddReminder = {
                                    selectedReminderId =
                                        null

                                    showEditReminderForm =
                                        false

                                    showAddReminderForm =
                                        true
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                    }
                }

                DashboardTab.BRACELET -> {
                    DashboardPlaceholderContent(
                        title =
                            "Bracelet",
                        description =
                            "Bracelet controls and status will appear here.",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                DashboardTab.PROFILE -> {
                    ProfileScreen(
                        isGuest =
                            isGuest,
                        displayName =
                            displayName,
                        email =
                            email,
                        providerName =
                            providerName,
                        accountStatus =
                            accountStatus,
                        onSignOut =
                            onSignOut,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

private fun createInitialReminders(): List<ReminderItem> {
    val now =
        Calendar.getInstance()

    val brushTeethTimes =
        listOf(
            ReminderTime(
                hour = 7,
                minute = 30
            ),
            ReminderTime(
                hour = 22,
                minute = 0
            )
        )

    val drinkWaterTimes =
        listOf(
            ReminderTime(
                hour = 9,
                minute = 0
            ),
            ReminderTime(
                hour = 11,
                minute = 0
            ),
            ReminderTime(
                hour = 13,
                minute = 0
            ),
            ReminderTime(
                hour = 15,
                minute = 0
            ),
            ReminderTime(
                hour = 17,
                minute = 0
            ),
            ReminderTime(
                hour = 19,
                minute = 0
            ),
            ReminderTime(
                hour = 21,
                minute = 0
            )
        )

    val medicineTimes =
        listOf(
            ReminderTime(
                hour = 8,
                minute = 0
            )
        )

    val brushTeethCompletedKeys =
        buildLatestPastOccurrenceKey(
            scheduledTimes =
                brushTeethTimes,
            now =
                now
        )

    val drinkWaterCompletedKeys =
        buildLatestPastOccurrenceKey(
            scheduledTimes =
                drinkWaterTimes,
            now =
                now
        )

    val medicineCompletedKeys =
        buildLatestPastOccurrenceKey(
            scheduledTimes =
                medicineTimes,
            now =
                now
        )

    return listOf(
        ReminderItem(
            id =
                "brush_teeth",
            badgeText =
                "T",
            title =
                "Brush teeth",
            schedule =
                "Every day • 7:30 AM and 10:00 PM",
            description =
                "Morning and nighttime dental routine.",
            activeDays =
                allReminderDays(),
            scheduledTimes =
                brushTeethTimes,
            isEnabled =
                true,
            completedOccurrenceKeys =
                brushTeethCompletedKeys
        ),
        ReminderItem(
            id =
                "drink_water",
            badgeText =
                "W",
            title =
                "Drink water",
            schedule =
                "Every 2 hours • 9:00 AM–9:00 PM",
            description =
                "A gentle reminder to stay hydrated.",
            activeDays =
                allReminderDays(),
            scheduledTimes =
                drinkWaterTimes,
            isEnabled =
                true,
            completedOccurrenceKeys =
                drinkWaterCompletedKeys
        ),
        ReminderItem(
            id =
                "evening_skincare",
            badgeText =
                "SK",
            title =
                "Evening skincare",
            schedule =
                "Every day • 8:30 PM",
            description =
                "Cleanse and moisturize before bed.",
            activeDays =
                allReminderDays(),
            scheduledTimes =
                listOf(
                    ReminderTime(
                        hour = 20,
                        minute = 30
                    )
                ),
            isEnabled =
                true
        ),
        ReminderItem(
            id =
                "morning_medicine",
            badgeText =
                "M",
            title =
                "Morning medicine",
            schedule =
                "Every day • 8:00 AM",
            description =
                "Take your scheduled morning medicine.",
            activeDays =
                allReminderDays(),
            scheduledTimes =
                medicineTimes,
            isEnabled =
                true,
            completedOccurrenceKeys =
                medicineCompletedKeys
        ),
        ReminderItem(
            id =
                "wash_hands_home",
            badgeText =
                "GPS",
            title =
                "Wash hands after arriving home",
            schedule =
                "Location based • Simulated",
            description =
                "Remind you to wash your hands after returning home.",
            activeDays =
                allReminderDays(),
            scheduledTimes =
                emptyList(),
            isEnabled =
                false
        )
    )
}

private fun buildLatestPastOccurrenceKey(
    scheduledTimes: List<ReminderTime>,
    now: Calendar
): List<String> {
    val latestPastOccurrence =
        scheduledTimes
            .map { reminderTime ->
                (
                        now.clone()
                                as Calendar
                        ).apply {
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
            .filter { occurrence ->
                !occurrence.after(now)
            }
            .maxByOrNull { occurrence ->
                occurrence.timeInMillis
            }

    return latestPastOccurrence
        ?.let { occurrence ->
            listOf(
                buildReminderOccurrenceKey(
                    calendar =
                        occurrence
                )
            )
        }
        .orEmpty()
}

private fun allReminderDays(): List<ReminderDay> {
    return ReminderDay.entries.toList()
}

private fun reminderDayFromLabel(
    label: String
): ReminderDay? {
    return when (label) {
        "Mon" -> {
            ReminderDay.MONDAY
        }

        "Tue" -> {
            ReminderDay.TUESDAY
        }

        "Wed" -> {
            ReminderDay.WEDNESDAY
        }

        "Thu" -> {
            ReminderDay.THURSDAY
        }

        "Fri" -> {
            ReminderDay.FRIDAY
        }

        "Sat" -> {
            ReminderDay.SATURDAY
        }

        "Sun" -> {
            ReminderDay.SUNDAY
        }

        else -> {
            null
        }
    }
}

private fun generateNextCustomReminderId(
    reminders: List<ReminderItem>
): String {
    val highestExistingNumber =
        reminders
            .mapNotNull { reminder ->
                reminder.id
                    .takeIf { id ->
                        id.startsWith(
                            CUSTOM_REMINDER_ID_PREFIX
                        )
                    }
                    ?.removePrefix(
                        CUSTOM_REMINDER_ID_PREFIX
                    )
                    ?.toIntOrNull()
            }
            .maxOrNull()
            ?: 0

    return "$CUSTOM_REMINDER_ID_PREFIX${highestExistingNumber + 1}"
}

private fun buildReminderBadge(
    title: String
): String {
    return title
        .trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "N"
}

private fun buildUpdatedReminderTimes(
    currentTimes: List<ReminderTime>,
    updatedFirstTime: ReminderTime
): List<ReminderTime> {
    if (currentTimes.size <= 1) {
        return listOf(
            updatedFirstTime
        )
    }

    return listOf(
        updatedFirstTime
    ) +
            currentTimes.drop(1)
}

private fun buildReminderSchedule(
    selectedDays: List<String>,
    scheduledTimes: List<ReminderTime>
): String {
    val repeatText =
        buildRepeatText(
            selectedDays
        )

    val timeText =
        scheduledTimes
            .sortedWith(
                compareBy(
                    ReminderTime::hour,
                    ReminderTime::minute
                )
            )
            .joinToString(
                separator =
                    " and "
            ) { reminderTime ->
                formatDashboardReminderTime(
                    hour =
                        reminderTime.hour,
                    minute =
                        reminderTime.minute
                )
            }

    return if (timeText.isBlank()) {
        repeatText
    } else {
        "$repeatText • $timeText"
    }
}

private fun buildRepeatText(
    selectedDays: List<String>
): String {
    val selectedDaySet =
        selectedDays.toSet()

    return when {
        selectedDaySet ==
                setOf(
                    "Mon",
                    "Tue",
                    "Wed",
                    "Thu",
                    "Fri",
                    "Sat",
                    "Sun"
                ) -> {
            "Every day"
        }

        selectedDaySet ==
                setOf(
                    "Mon",
                    "Tue",
                    "Wed",
                    "Thu",
                    "Fri"
                ) -> {
            "Weekdays"
        }

        selectedDaySet ==
                setOf(
                    "Sat",
                    "Sun"
                ) -> {
            "Weekends"
        }

        else -> {
            selectedDays.joinToString(
                separator =
                    ", "
            )
        }
    }
}

private fun formatDashboardReminderTime(
    hour: Int,
    minute: Int
): String {
    val period =
        if (hour >= 12) {
            "PM"
        } else {
            "AM"
        }

    val displayHour =
        when {
            hour == 0 -> {
                12
            }

            hour > 12 -> {
                hour - 12
            }

            else -> {
                hour
            }
        }

    return String.format(
        Locale.ENGLISH,
        "%d:%02d %s",
        displayHour,
        minute,
        period
    )
}

@Composable
private fun DashboardBottomNavigation(
    selectedTab: DashboardTab,
    onTabSelected: (DashboardTab) -> Unit
) {
    NavigationBar(
        containerColor =
            Color.White,
        tonalElevation =
            8.dp
    ) {
        DashboardTab.entries
            .forEach { tab ->
                NavigationBarItem(
                    selected =
                        selectedTab ==
                                tab,
                    onClick = {
                        onTabSelected(
                            tab
                        )
                    },
                    icon = {
                        Icon(
                            painter =
                                painterResource(
                                    id =
                                        tab.iconResource
                                ),
                            contentDescription =
                                tab.title
                        )
                    },
                    label = {
                        Text(
                            text =
                                tab.title,
                            fontSize =
                                12.sp,
                            fontWeight =
                                if (
                                    selectedTab ==
                                    tab
                                ) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                }
                        )
                    },
                    alwaysShowLabel =
                        true,
                    colors =
                        NavigationBarItemDefaults
                            .colors(
                                selectedIconColor =
                                    SafeTouchDeepBlue,
                                selectedTextColor =
                                    SafeTouchDeepBlue,
                                indicatorColor =
                                    SafeTouchBlue
                                        .copy(
                                            alpha =
                                                0.13f
                                        ),
                                unselectedIconColor =
                                    SafeTouchBodyText,
                                unselectedTextColor =
                                    SafeTouchBodyText
                            )
                )
            }
    }
}

@Composable
private fun DashboardPlaceholderContent(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier =
            modifier.padding(
                horizontal =
                    24.dp
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {
        Text(
            text =
                title,
            fontSize =
                30.sp,
            fontWeight =
                FontWeight.Bold,
            color =
                SafeTouchDeepBlue,
            textAlign =
                TextAlign.Center
        )

        Spacer(
            modifier =
                Modifier.height(
                    12.dp
                )
        )

        Text(
            text =
                description,
            fontSize =
                16.sp,
            color =
                SafeTouchDarkText,
            textAlign =
                TextAlign.Center,
            lineHeight =
                23.sp
        )
    }
}