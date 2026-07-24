package com.yazan.safetouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.model.ReminderDay
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.model.ReminderTime
import com.yazan.safetouch.ui.components.SafeTouchBackButton
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.ui.theme.SafeTouchSuccess
import com.yazan.safetouch.utils.findNextReminderOccurrence
import com.yazan.safetouch.utils.findReminderOccurrencesForDate
import com.yazan.safetouch.utils.formatOccurrenceLabel
import com.yazan.safetouch.utils.isReminderOccurrenceCompleted
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ReminderDetailsScreen(
    reminder: ReminderItem,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var currentTimeMillis by remember {
        mutableStateOf(
            System.currentTimeMillis()
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)

            currentTimeMillis =
                System.currentTimeMillis()
        }
    }

    val currentCalendar = remember(
        currentTimeMillis
    ) {
        Calendar.getInstance().apply {
            timeInMillis = currentTimeMillis
        }
    }

    val todayOccurrences = remember(
        reminder,
        currentTimeMillis
    ) {
        findReminderOccurrencesForDate(
            reminders = listOf(reminder),
            date = currentCalendar
        )
    }

    val completedTodayCount = remember(
        reminder,
        todayOccurrences,
        currentTimeMillis
    ) {
        todayOccurrences.count { occurrence ->
            isReminderOccurrenceCompleted(
                reminder = reminder,
                occurrenceCalendar =
                    occurrence.toCalendar(),
                now = currentCalendar
            )
        }
    }

    val nextOccurrence = remember(
        reminder,
        currentTimeMillis
    ) {
        findNextReminderOccurrence(
            reminders = listOf(reminder),
            now = currentCalendar
        )
    }

    val todayProgressText =
        buildTodayProgressText(
            completedOccurrences =
                completedTodayCount,
            totalOccurrences =
                todayOccurrences.size
        )

    val nextOccurrenceText = when {
        !reminder.isEnabled -> {
            "This reminder is disabled."
        }

        reminder.scheduledTimes.isEmpty() -> {
            "Location based • No fixed time"
        }

        nextOccurrence == null -> {
            "No upcoming occurrence"
        }

        else -> {
            formatOccurrenceLabel(
                occurrence = nextOccurrence,
                now = currentCalendar
            ).replace(
                oldValue = "\n",
                newValue = " "
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 24.dp,
                vertical = 20.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            SafeTouchBackButton(
                onClick = onBack
            )

            Text(
                text = "Reminder Details",
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 48.dp),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue,
                textAlign = TextAlign.Center
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        ReminderHeaderCard(
            reminder = reminder
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        ReminderDetailsCard(
            title = "Schedule"
        ) {
            ReminderInformationRow(
                label = "Repeat",
                value = formatReminderDays(
                    days = reminder.activeDays
                )
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            ReminderInformationRow(
                label = "Time",
                value = formatReminderTimes(
                    times = reminder.scheduledTimes
                )
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            ReminderInformationRow(
                label = "Schedule summary",
                value = reminder.schedule
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        ReminderDetailsCard(
            title = "Status"
        ) {
            ReminderInformationRow(
                label = "Reminder",
                value = if (reminder.isEnabled) {
                    "Enabled"
                } else {
                    "Disabled"
                },
                valueColor =
                    if (reminder.isEnabled) {
                        SafeTouchSuccess
                    } else {
                        SafeTouchBodyText
                    }
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            ReminderInformationRow(
                label = "Today's progress",
                value = todayProgressText,
                valueColor =
                    if (completedTodayCount > 0) {
                        SafeTouchSuccess
                    } else {
                        SafeTouchDarkText
                    }
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            ReminderInformationRow(
                label = "Next occurrence",
                value = nextOccurrenceText
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Button(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                    SafeTouchDeepBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Edit Reminder",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedButton(
            onClick = {
                showDeleteDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                width = 1.dp,
                color = Color(0xFFD94A4A)
            ),
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor =
                        Color(0xFFD94A4A)
                )
        ) {
            Text(
                text = "Delete Reminder",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text(
                    text = "Delete reminder?",
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchDarkText
                )
            },
            text = {
                Text(
                    text = "This will permanently remove “${reminder.title}” and its completion history.",
                    color = SafeTouchBodyText,
                    lineHeight = 21.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    }
                ) {
                    Text(
                        text = "Delete",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD94A4A)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.Bold,
                        color = SafeTouchDeepBlue
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun ReminderHeaderCard(
    reminder: ReminderItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                Color.White.copy(
                    alpha = 0.95f
                )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(
                alpha = 0.14f
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .background(
                        color =
                            SafeTouchBlue.copy(
                                alpha = 0.12f
                            ),
                        shape =
                            RoundedCornerShape(
                                18.dp
                            )
                    )
                    .padding(
                        horizontal = 17.dp,
                        vertical = 15.dp
                    ),
                contentAlignment =
                    Alignment.Center
            ) {
                Text(
                    text = reminder.badgeText,
                    fontSize =
                        if (
                            reminder.badgeText.length >
                            2
                        ) {
                            11.sp
                        } else {
                            18.sp
                        },
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchDeepBlue
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = reminder.title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchDarkText
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = reminder.description,
                    fontSize = 14.sp,
                    color = SafeTouchBodyText,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun ReminderDetailsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                Color.White.copy(
                    alpha = 0.95f
                )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(
                alpha = 0.12f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDarkText
            )

            Spacer(
                modifier = Modifier.height(17.dp)
            )

            content()
        }
    }
}

@Composable
private fun ReminderInformationRow(
    label: String,
    value: String,
    valueColor: Color = SafeTouchDarkText
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.40f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = SafeTouchBodyText
        )

        Text(
            text = value,
            modifier = Modifier.weight(0.60f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            lineHeight = 20.sp
        )
    }
}

private fun buildTodayProgressText(
    completedOccurrences: Int,
    totalOccurrences: Int
): String {
    return when {
        totalOccurrences == 0 -> {
            "No timed occurrences scheduled today"
        }

        completedOccurrences >=
                totalOccurrences -> {
            "All $totalOccurrences completed today"
        }

        completedOccurrences == 0 -> {
            "0 of $totalOccurrences completed today"
        }

        else -> {
            "$completedOccurrences of $totalOccurrences completed today"
        }
    }
}

private fun formatReminderDays(
    days: List<ReminderDay>
): String {
    val daySet = days.toSet()

    return when {
        daySet.isEmpty() -> {
            "No repeat days"
        }

        daySet ==
                ReminderDay.entries.toSet() -> {
            "Every day"
        }

        daySet == setOf(
            ReminderDay.MONDAY,
            ReminderDay.TUESDAY,
            ReminderDay.WEDNESDAY,
            ReminderDay.THURSDAY,
            ReminderDay.FRIDAY
        ) -> {
            "Weekdays"
        }

        daySet == setOf(
            ReminderDay.SATURDAY,
            ReminderDay.SUNDAY
        ) -> {
            "Weekends"
        }

        else -> {
            ReminderDay.entries
                .filter { day ->
                    day in daySet
                }
                .joinToString(
                    separator = ", "
                ) { day ->
                    day.shortLabel
                }
        }
    }
}

private fun formatReminderTimes(
    times: List<ReminderTime>
): String {
    if (times.isEmpty()) {
        return "No fixed time"
    }

    return times
        .sortedWith(
            compareBy(
                ReminderTime::hour,
                ReminderTime::minute
            )
        )
        .joinToString(
            separator = " and "
        ) { reminderTime ->
            formatReminderTime(
                reminderTime = reminderTime
            )
        }
}

private fun formatReminderTime(
    reminderTime: ReminderTime
): String {
    val period =
        if (reminderTime.hour >= 12) {
            "PM"
        } else {
            "AM"
        }

    val displayHour = when {
        reminderTime.hour == 0 -> 12
        reminderTime.hour > 12 ->
            reminderTime.hour - 12

        else -> reminderTime.hour
    }

    return String.format(
        Locale.ENGLISH,
        "%d:%02d %s",
        displayHour,
        reminderTime.minute,
        period
    )
}