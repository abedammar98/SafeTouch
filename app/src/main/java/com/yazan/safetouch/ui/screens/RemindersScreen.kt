package com.yazan.safetouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.ui.theme.SafeTouchSuccess
import com.yazan.safetouch.utils.ReminderOccurrence
import com.yazan.safetouch.utils.findNextReminderOccurrence
import com.yazan.safetouch.utils.findReminderOccurrencesForDate
import com.yazan.safetouch.utils.formatOccurrenceLabel
import com.yazan.safetouch.utils.formatOccurrenceTime
import com.yazan.safetouch.utils.isReminderOccurrenceCompleted
import java.util.Calendar
import kotlinx.coroutines.delay

private data class ReminderCardStatus(
    val text: String,
    val hasCompletedOccurrenceToday: Boolean
)

@Composable
fun RemindersScreen(
    reminders: List<ReminderItem>? = null,
    onReminderEnabledChange: (String, Boolean) -> Unit = { _, _ -> },
    onReminderSelected: (String) -> Unit = {},
    onAddReminder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var localReminders by rememberSaveable {
        mutableStateOf(createFallbackReminders())
    }

    var currentTimeMillis by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    val currentCalendar = remember(currentTimeMillis) {
        Calendar.getInstance().apply {
            timeInMillis = currentTimeMillis
        }
    }

    val displayedReminders = reminders ?: localReminders

    val activeReminderCount = displayedReminders.count { reminder ->
        reminder.isEnabled
    }

    val cardStatusByReminderId = remember(
        displayedReminders,
        currentTimeMillis
    ) {
        displayedReminders.associate { reminder ->
            reminder.id to buildReminderCardStatus(
                reminder = reminder,
                now = currentCalendar
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 24.dp
            )
    ) {
        Text(
            text = "Reminders",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDeepBlue
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Manage the self-care reminders sent to your bracelet.",
            fontSize = 15.sp,
            color = SafeTouchBodyText,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        ReminderSummaryCard(
            activeReminderCount = activeReminderCount,
            totalReminderCount = displayedReminders.size
        )

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Your reminders",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(modifier = Modifier.height(12.dp))

        displayedReminders.forEachIndexed { index, reminder ->
            val cardStatus =
                cardStatusByReminderId[reminder.id]
                    ?: ReminderCardStatus(
                        text = "No upcoming time",
                        hasCompletedOccurrenceToday = false
                    )

            ReminderItemCard(
                reminder = reminder,
                cardStatus = cardStatus,
                onClick = {
                    onReminderSelected(reminder.id)
                },
                onEnabledChange = { enabled ->
                    if (reminders != null) {
                        onReminderEnabledChange(
                            reminder.id,
                            enabled
                        )
                    } else {
                        localReminders = localReminders.map { item ->
                            if (item.id == reminder.id) {
                                item.copy(
                                    isEnabled = enabled
                                )
                            } else {
                                item
                            }
                        }
                    }
                }
            )

            if (index < displayedReminders.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddReminder,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SafeTouchDeepBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Add Reminder",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun ReminderSummaryCard(
    activeReminderCount: Int,
    totalReminderCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = SafeTouchBlue.copy(alpha = 0.12f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = activeReminderCount.toString(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchDeepBlue
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 15.dp)
            ) {
                Text(
                    text = "$activeReminderCount active reminders",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchDarkText
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "$totalReminderCount reminders are currently saved.",
                    fontSize = 13.sp,
                    color = SafeTouchBodyText
                )
            }

            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFFE7F7F0),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .padding(
                        horizontal = 11.dp,
                        vertical = 7.dp
                    )
            ) {
                Text(
                    text = "Synced",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchSuccess
                )
            }
        }
    }
}

@Composable
private fun ReminderItemCard(
    reminder: ReminderItem,
    cardStatus: ReminderCardStatus,
    onClick: () -> Unit,
    onEnabledChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(
                alpha = if (reminder.isEnabled) {
                    0.96f
                } else {
                    0.78f
                }
            )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (reminder.isEnabled) {
                4.dp
            } else {
                1.dp
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (reminder.isEnabled) {
                SafeTouchBlue.copy(alpha = 0.13f)
            } else {
                SafeTouchBodyText.copy(alpha = 0.10f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        color = if (reminder.isEnabled) {
                            SafeTouchBlue.copy(alpha = 0.12f)
                        } else {
                            SafeTouchBodyText.copy(alpha = 0.08f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = reminder.badgeText,
                    fontSize = if (reminder.badgeText.length > 2) {
                        11.sp
                    } else {
                        16.sp
                    },
                    fontWeight = FontWeight.Bold,
                    color = if (reminder.isEnabled) {
                        SafeTouchDeepBlue
                    } else {
                        SafeTouchBodyText
                    }
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = 14.dp,
                        end = 10.dp
                    )
            ) {
                Text(
                    text = reminder.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (reminder.isEnabled) {
                        SafeTouchDarkText
                    } else {
                        SafeTouchBodyText
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = reminder.schedule,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (reminder.isEnabled) {
                        SafeTouchDeepBlue
                    } else {
                        SafeTouchBodyText
                    },
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = reminder.description,
                    fontSize = 12.sp,
                    color = SafeTouchBodyText,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(9.dp))

                Box(
                    modifier = Modifier
                        .background(
                            color = when {
                                !reminder.isEnabled -> {
                                    SafeTouchBodyText.copy(alpha = 0.08f)
                                }

                                cardStatus.hasCompletedOccurrenceToday -> {
                                    Color(0xFFE7F7F0)
                                }

                                else -> {
                                    Color(0xFFF0F7FD)
                                }
                            },
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                ) {
                    Text(
                        text = cardStatus.text,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            !reminder.isEnabled -> {
                                SafeTouchBodyText
                            }

                            cardStatus.hasCompletedOccurrenceToday -> {
                                SafeTouchSuccess
                            }

                            else -> {
                                SafeTouchDeepBlue
                            }
                        },
                        lineHeight = 15.sp
                    )
                }
            }

            Switch(
                checked = reminder.isEnabled,
                onCheckedChange = onEnabledChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SafeTouchBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFC5D3DE),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

private fun buildReminderCardStatus(
    reminder: ReminderItem,
    now: Calendar
): ReminderCardStatus {
    if (!reminder.isEnabled) {
        return ReminderCardStatus(
            text = "Disabled",
            hasCompletedOccurrenceToday = false
        )
    }

    if (reminder.scheduledTimes.isEmpty()) {
        return ReminderCardStatus(
            text = "Location based • No fixed time",
            hasCompletedOccurrenceToday = false
        )
    }

    val todayOccurrences = findReminderOccurrencesForDate(
        reminders = listOf(reminder),
        date = now
    )

    val completedTodayCount =
        todayOccurrences.count { occurrence ->
            isReminderOccurrenceCompleted(
                reminder = reminder,
                occurrenceCalendar = occurrence.toCalendar(),
                now = now
            )
        }

    val totalTodayCount = todayOccurrences.size

    val completionText = when {
        totalTodayCount == 0 -> {
            null
        }

        completedTodayCount >= totalTodayCount -> {
            "All $totalTodayCount completed today"
        }

        completedTodayCount > 0 -> {
            "$completedTodayCount of $totalTodayCount completed today"
        }

        else -> {
            null
        }
    }

    val nextOccurrence = findNextReminderOccurrence(
        reminders = listOf(reminder),
        now = now
    )

    val nextOccurrenceText =
        nextOccurrence?.let { occurrence ->
            formatReminderOccurrenceForCard(
                occurrence = occurrence,
                now = now
            )
        }

    val statusText = when {
        completionText != null &&
                nextOccurrenceText != null -> {
            "$completionText • Next: $nextOccurrenceText"
        }

        completionText != null -> {
            completionText
        }

        nextOccurrenceText != null -> {
            "Next: $nextOccurrenceText"
        }

        else -> {
            "No upcoming time"
        }
    }

    return ReminderCardStatus(
        text = statusText,
        hasCompletedOccurrenceToday =
            completedTodayCount > 0
    )
}

private fun formatReminderOccurrenceForCard(
    occurrence: ReminderOccurrence,
    now: Calendar
): String {
    val occurrenceCalendar = occurrence.toCalendar()

    return if (
        occurrenceCalendar.get(Calendar.YEAR) ==
        now.get(Calendar.YEAR) &&
        occurrenceCalendar.get(Calendar.DAY_OF_YEAR) ==
        now.get(Calendar.DAY_OF_YEAR)
    ) {
        "Today ${formatOccurrenceTime(occurrence)}"
    } else {
        formatOccurrenceLabel(
            occurrence = occurrence,
            now = now
        ).replace(
            oldValue = "\n",
            newValue = " "
        )
    }
}

private fun createFallbackReminders(): List<ReminderItem> {
    return listOf(
        ReminderItem(
            id = "brush_teeth",
            badgeText = "T",
            title = "Brush teeth",
            schedule = "Every day • 7:30 AM and 10:00 PM",
            description = "Morning and nighttime dental routine.",
            isEnabled = true
        ),
        ReminderItem(
            id = "drink_water",
            badgeText = "W",
            title = "Drink water",
            schedule = "Every 2 hours • 9:00 AM–9:00 PM",
            description = "A gentle reminder to stay hydrated.",
            isEnabled = true
        ),
        ReminderItem(
            id = "evening_skincare",
            badgeText = "SK",
            title = "Evening skincare",
            schedule = "Every day • 8:30 PM",
            description = "Cleanse and moisturize before bed.",
            isEnabled = true
        ),
        ReminderItem(
            id = "morning_medicine",
            badgeText = "M",
            title = "Morning medicine",
            schedule = "Every day • 8:00 AM",
            description = "Take your scheduled morning medicine.",
            isEnabled = true
        ),
        ReminderItem(
            id = "wash_hands_home",
            badgeText = "GPS",
            title = "Wash hands after arriving home",
            schedule = "Location based • Simulated",
            description = "Remind you to wash your hands after returning home.",
            isEnabled = false
        )
    )
}